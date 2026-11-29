# Antom 跨境收单集成（CKP Hosted 沙箱）

> 状态（2026-11-29 更新）：代码已落地并入 master（`3b979ba`），沙箱**端到端已跑通**：
> 下单拿 `normalUrl` → 浏览器打开托管收银台 → 官方测试卡付款成功 → 主动查询回写交易单（`YJS`）→ 退款受理并落 `refundId`。
> 唯一未验证的是**异步通知**：`notify-url` 仍是内网地址，Antom 从公网推不进来，需隧道；本次用"主动查询"补上了同一段改单逻辑。

## 一、为什么选 CKP Hosted

项目是"下单即付"的一次性付款（One-time Payments），没有订阅、没有分账、没有卡绑定。

- 选 **CKP Hosted（托管收银台）**：服务端只调 `createPaymentSession` 拿一个 `normalUrl`，买家在 Antom 页面上选支付方式，卡信息不经过我们的系统，PCI 面积最小。
- 不选 **Client-side SDK / APM**：要引入 Antom 前端 SDK，改小程序与后台的支付调用栈，收益只是少一次跳转，不值得。
- 不选 **In-store / Agreement**：业务形态不符。

## 二、已落地的代码

| 文件 | 作用 |
| --- | --- |
| `xfjz-api/.../PayChannelEnum.java` | 新增 `ANTOM("Antom跨境收单")` |
| `xfjz-trade/pom.xml` | 加 `com.alipay.global.sdk:global-open-sdk-java:2.1.17` |
| `xfjz-trade/.../config/AntomPayProperties.java` | `xinfei.antom.*` 配置：clientId、双密钥、网关、通知/跳转地址、币种、调试日志开关 |
| `xfjz-trade/.../config/AntomClientConfig.java` | 装配 `DefaultAlipayClient`；缺 clientId 时不建 Bean，缺密钥直接拒绝启动 |
| `xfjz-trade/.../config/AntomApiLogger.java` | 请求/响应/通知落 `antom_debug.log`，私钥、卡号、CVV 打码 |
| `xfjz-trade/.../handler/antom/AntomNativePayHandler.java` | `createPaymentSession` → `normalUrl` 写 `qr_code`，状态置 `FKZ` |
| `xfjz-trade/.../handler/antom/AntomBasicPayHandler.java` | 查询/关单/退款/退款查询 |
| `xfjz-trade/.../controller/open/AntomNotifyController.java` | `/trade/open/notify/antom/{enterpriseId}`，验签 + 防重放 + ACK |
| `xfjz-trade/.../controller/open/AntomReturnController.java` | `/trade/open/antom/return`，付款完成后 Antom 跳回的落地页（只提示，不查单不改单） |
| `xfjz-trade/.../service/NotifyService.java` + `NotifyServiceImpl` | 新增 `antomPayNotify`，复用原有 `updateTrading`（分布式锁、终态幂等、金额校验、发 MQ） |
| `xfjz-orders/.../porperties/TradeProperties.java` | 新增 `antomEnterpriseId=1000003` |
| `xfjz-orders/.../OrdersCreateServiceImpl.java` | `enterpriseIdOf` 补 ANTOM 分支 |
| `sql/xfjz_trade_pay_channel_antom.sql` | 渠道行，密钥字段写"看环境变量"，不落表 |

几个实现上的取舍，写在这里免得以后被当成 bug：

1. **企业标识用数字，不用 clientId**。项目 `pay_channel.enterprise_id` 是 bigint，订单侧 `NativePayReqDTO` 也按 Long 传递，所以 ANTOM 用内部固定值 `1000003`，Antom 的 `clientId`（字符串）落 `pay_channel.app_id`。
2. **`normalUrl` 落 `qr_code` 而不是 `place_order_msg`**。URL 带 `sessionData`，长度 1.4k 左右，`place_order_msg` 只有 `varchar(255)`，硬塞会报 `Data too long`。`qr_code` 是 `text`，且这个字段本来就是"给前端的支付凭证"，CKP 场景下前端拿到的是一个可打开的 URL，不是二维码图，所以 `NativePayServiceImpl` 对 ANTOM 跳过二维码生成。
3. **退款靠 `transactionId` 反查 paymentId**。Antom 退款 API 只认 `paymentId`，`RefundRecord` 里没这个字段，所以 `refundTrading` 先按交易单号回查 `Trading.transactionId`（支付查询或通知时写入），查不到就报"缺少 paymentId"。
4. **退款是异步受理**。首次 `refund` 返回 `REFUND_IN_PROCESS`（`resultStatus=U`）并带 `refundId`，这属于"已提交"，必须落 `refundId` + 状态 `SENDING(1)`，交给 `refundJob` 轮询终态；早期实现把它当失败直接抛异常，事务回滚连 `refundId` 都存不下来，已修。
5. **验签必须用原始 body**。`WebhookTool.checkSignature` 的签名串含 body 原文，反序列化再序列化会改空白与转义，验签必挂。控制器直接吃 `HttpEntity<String>`。
6. **只处理成功通知**。`notifyType=PAYMENT_RESULT` 且 `paymentStatus=SUCCESS` 才置付款；`result.resultStatus` 非 `S` 的一律只记日志返回 ACK，不改单。
7. **`resultStatus=S` 不等于已付款**。它只代表"接口调通"，所以下单成功只置 `FKZ`（付款中）。

## 三、沙箱端到端验证结果（2026-11-29）

| 环节 | 结果 |
| --- | --- |
| 渠道行入库 | `pay_channel` ANTOM 行 `1456996281682617003`，`app_id=SANDBOX_5YHZ8J30UN2R04934` |
| 凭据注入 | Nacos `xfjz/xfjz-trade.yaml` 的 `xinfei.antom` 段；trade 装配日志 `gateway=https://open-sea-global.alipay.com` |
| 下单 | `POST /trade/inner/native`（ANTOM / 0.01）返回 1423 字符 `normalUrl`，落库 `trading_state=2`、`place_order_code=SUCCESS` |
| 收银台 | 浏览器打开 `normalUrl` 正常渲染：`$0.01`、备注、银行卡表单，约 10 秒完成渲染 |
| 付款 | Antom 官方测试卡 `4054695723100768`（CVV/有效期/持卡人随意），成功页显示订单号与卡尾号 |
| 改单 | `GET /trade/inner/tradings/findTradResultByTradingOrderNo?tradingOrderNo=...` 走 `inquiryPayment`，`paymentStatus=SUCCESS`，写入 `transactionId`，`trading_state=4(YJS)` |
| 退款 | `POST /trade/inner/refund-record/refund` 返回 `refundId`、`refund_status=1(退款中)`；`inquiryRefund` 复查 `refundStatus=SUCCESS` |
| 跳回页 | Antom 付款后按 `paymentRedirectUrl` 跳 `/trade/open/antom/return?tradingOrderNo=...`（页面可达性取决于配置的主机 IP） |

实测单号（沙箱，可复查）：

- `2126925859737571330` → paymentId `202611292940108001001886A0240345319`，退款 refundId `202611292940108013001886A0235856645`
- `2126928354538954754` → paymentId `202611292940108001001882F0240286091`，退款 refundId `202611292940108013001882F0235967297`

第一笔退款当时因第 4 条缺陷回滚，退款单未落库，已在 `refund_record` 补录一条（`memo` 注明"沙箱自检补录"），本地与 Antom 侧一致。

## 四、金额与币种口径（联调用，上线必须改）

- 项目内部金额是人民币元（`BigDecimal`，两位小数）。
- Antom 要求最小货币单位整数，沙箱默认走 `USD`。
- 当前实现：`value = 元 × 100`，即"把 1 元当 1 美元"送出去。沙箱不产生真实扣款，只用于链路验证。
- 上线前必须做两件事：按结算币种配 `xinfei.antom.currency`；按实时汇率把人民币换算成结算币种。

## 五、踩过的坑（照着这里改，别重复试错）

1. `paymentNotifyUrl` 必填：`PARAM_ILLEGAL: paymentNotifyUrl is empty.`
2. `paymentRedirectUrl` 同样必填：`PARAM_ILLEGAL illegal parameter:paymentRedirectUrl can not be empty`。只校验 notify 不校验 redirect 就会在落库阶段被 `place_order_msg` 长度问题掩盖成"统一下单交易失败"。
3. `place_order_msg` 是 `varchar(255)`，`normalUrl` 塞不进去（`Data truncation: Data too long`）。
4. `NativePayServiceImpl` 的 `catch (Exception)` 会把真实异常换成"统一下单交易失败"，根因只在上一条 `log.error` 里，排错先搜"统一收单线下交易预创建异常"。
5. **主机地址别照抄**：trade 跑在本机（`192.168.10.151`），`192.168.20.88` 是 MySQL/Nacos 的虚拟机；配成 `.88` 会得到 `ERR_CONNECTION_REFUSED`。
6. `mysql.exe` 参数必须写 `--host=...` 长格式，`-h192.168...` 会被 PowerShell 截成 `192`，`-p 123456` 会转成交互输入密码并挂死。
7. Nacos 3.x 只能走 v3 `GET/POST /nacos/v3/admin/cs/config`：参数（dataId/groupName/namespaceId/type/accessToken）走 query，`content` 必须 **form-urlencoded** 提交，用 JSON body 会报 `Required parameter 'groupName' ... is not present`。

## 六、还没做的（按优先级）

1. **公网回调**：`notify-url` 现在是内网 `http://192.168.10.151:11505/trade/open/notify/antom/1000003`，Antom 推不进来。起隧道（cpolar/ngrok）换成域名后，才能验证 `notifyPayment` → `antomPayNotify` → `updateTrading` 这条路径；验签按 path 比对，网关没做 StripPrefix，路径保持不变即可。
2. **开总开关**：`xfjz_foundations.sys_config` 的 `pay.realEnabled=false → true`，`pay.realChannel=ANTOM`。不开时订单侧走"沙箱直通"直接置已付款，根本到不了 Antom。
3. **orders-manager 重打包**：`TradeProperties` 与 `OrdersCreateServiceImpl` 改了，订单侧发起 ANTOM 的路径还没在真实订单上跑过。
4. **认领沙箱**：`claimUrl` 截止 `2026-12-06`，过期前去 Dashboard 认领，否则拿不到可视化订单与报表。
5. **`refundJob` 轮询**：靠 XXL-Job 调度，本地没调度中心时不会自动跑；退款终态验证用 `inquiryRefund` 手动复查即可。

## 七、和支付宝沙箱那条线的关系

两条线互不影响，共用同一套交易域状态机与回调落库逻辑：

- 支付宝沙箱走 `ALI_PAY` + `AliNativePayHandler`（官方 `alipay-sdk-java 4.40.1097.ALL`），回调 `/trade/open/notify/alipay/{enterpriseId}`。
- Antom 走 `ANTOM` + `AntomNativePayHandler`，回调 `/trade/open/notify/antom/{enterpriseId}`。
- MOCK（自建收银台）与 OFFLINE（线下收款）已在前批次落地，`pay.realChannel` 可以只放一个渠道做单渠道联调。
