# Antom 跨境收单集成（CKP Hosted 沙箱）

> 状态：代码已落地并推送（commit `3b979ba`），编译通过；CLI 自检成功拿到托管收银台链接。
> 但本机 `192.168.20.88`（MySQL 3306 / Nacos 8848）当前连不上，落库、写配置、重启服务、端到端验证均未执行。

## 一、为什么选 CKP Hosted

项目是"下单即付"的一次性付款（One-time Payments），没有订阅、没有分账、没有卡绑定。

- 选 **CKP Hosted（托管收银台）**：服务端只调 `createPaymentSession` 拿一个 `normalUrl`，买家在 Antom 页面上选支付方式，卡信息不经过我们的系统，PCI 面积最小，和现有"返回一个二维码/链接让前端渲染"的流程天然对齐。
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
| `xfjz-trade/.../handler/antom/AntomNativePayHandler.java` | `createPaymentSession` → `normalUrl` 写进 `placeOrderMsg`，状态置 `FKZ` |
| `xfjz-trade/.../handler/antom/AntomBasicPayHandler.java` | 查询/关单/退款/退款查询 |
| `xfjz-trade/.../controller/open/AntomNotifyController.java` | `/trade/open/notify/antom/{enterpriseId}`，验签 + 防重放 + ACK |
| `xfjz-trade/.../service/NotifyService.java` + `NotifyServiceImpl` | 新增 `antomPayNotify`，复用原有 `updateTrading`（分布式锁、终态幂等、金额校验、发 MQ） |
| `xfjz-orders/.../porperties/TradeProperties.java` | 新增 `antomEnterpriseId=1000003` |
| `xfjz-orders/.../OrdersCreateServiceImpl.java` | `enterpriseIdOf` 补 ANTOM 分支 |
| `sql/xfjz_trade_pay_channel_antom.sql` | 渠道行，密钥字段写"看环境变量"，不落表 |

几个实现上的取舍，写在这里免得以后被当成 bug：

1. **企业标识用数字，不用 clientId**。项目 `pay_channel.enterprise_id` 是 bigint，订单侧 `NativePayReqDTO` 也按 Long 传递，所以 ANTOM 用内部固定值 `1000003`，Antom 的 `clientId`（字符串）落 `pay_channel.app_id`。这样不用动交易域的查询契约。
2. **退款靠 `transactionId` 反查 paymentId**。Antom 退款 API 只认 `paymentId`，`RefundRecord` 里没这个字段，所以 `refundTrading` 先按交易单号回查到 `Trading.transactionId`（支付成功或查询时写入），查不到就报"缺少 paymentId"。退款前必须先有过一次成功的支付查询或支付通知。
3. **验签必须用原始 body**。`WebhookTool.checkSignature` 的签名串包含 body 原文，反序列化再序列化会改变空白与转义，验签必挂。控制器直接吃 `HttpEntity<String>`。
4. **只处理成功通知**。`notifyType=PAYMENT_RESULT` 且 `paymentStatus=SUCCESS` 才置付款；通知本身 `result.resultStatus` 非 `S` 的一律只记日志返回 ACK，不改单。
5. **前后端共用的 `getResult()`**。SDK 里 `resultStatus=S` 只代表"接口调通"，不代表"买家已付款"，所以下单成功只置 `FKZ`（付款中）。
6. **`paymentNotifyUrl` 是必填**。CLI 自检第一把就报了 `PARAM_ILLEGAL: paymentNotifyUrl is empty.`，代码里已强制校验非空，没配直接拒绝下单。

## 三、沙箱自检（已通过）

用 Antom CLI 走同一套沙箱凭据调 `create-payment-session`：

```powershell
antom payments create-payment-session -d '{... "productCode":"CASHIER_PAYMENT","productScene":"CHECKOUT_PAYMENT" ...}' --json
```

返回 `resultStatus=S`，拿到 `normalUrl`（`https://checkout.antom.com/checkout-page/pages/payment/index.html?sessionData=...`）与 `paymentSessionExpiryTime`（约 1 小时）。

结论：网关、clientId、商户私钥签名、公钥体系、商品码与场景值全部可用；`CHECKOUT_PAYMENT` 被正常识别（回包里 `productScene` 原样带回）。这一把只验证了"下单段"，**没有验证付款、通知、退款**。

沙箱有效期：`expiresAt 2027-01-28`；`claimUrl` 认领截止 `2026-12-06`，过期前要在 Antom Dashboard 认领，否则后续拿不到可视化订单与报表。

## 四、金额与币种口径（联调用，上线必须改）

- 项目内部金额是人民币元（`BigDecimal`，两位小数）。
- Antom 要求最小货币单位整数，沙箱默认走 `USD`。
- 当前实现：`value = 元 × 100`，即"把 1 元当 1 美元"送出去。沙箱不产生真实扣款，只用于链路验证。
- 上线前必须做两件事：按结算币种配 `xinfei.antom.currency`；按实时汇率把人民币换算成结算币种，不能继续"元当美元"。

## 五、未完成：等 `192.168.20.88` 恢复

本次执行时 `192.168.20.88` 的 `3306`（MySQL）、`8848`（Nacos）均不通，`22` 可连但无免密凭据，因此以下四步没做：

1. **入库渠道行**（需 MySQL）
   ```powershell
   Get-Content D:\MyCode\xfjz\sql\xfjz_trade_pay_channel_antom.sql -Raw |
     & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" `
       "--host=192.168.20.88" "--port=3306" "--user=xfjz" "--password=123456" "--default-character-set=utf8mb4"
   ```
   注意 `mysql.exe` 的参数必须写成 `--host=...` 长格式，`-h192.168...` 在 PowerShell 里会被截成 `192`，`-p 123456`（带空格）会转成交互输入密码并挂死。

2. **注入三项凭据（推荐环境变量，不写 Nacos）**
   `application.yml` 里 `client-id`、`merchant-private-key`、`antom-public-key` 都是 `${ANTOM_xxx:}` 占位符，启动时注入即可，私钥不进配置中心、不进仓库：

   ```powershell
   # 从 Antom CLI 本地 profile 取（同一套沙箱凭据，勿贴到聊天/日志）
   $p = (& "C:\Users\itxinfei\AppData\Local\Antom\bin\antom.exe" profile list --json | ConvertFrom-Json)
   ```
   把取到的值分别设为进程环境变量 `ANTOM_CLIENT_ID` / `ANTOM_MERCHANT_PRIVATE_KEY` / `ANTOM_PUBLIC_KEY`，再启动 trade。

   备选（写 Nacos）：`namespaceId=xfjz`、`dataId=xfjz-trade.yaml`、`groupName=DEFAULT_GROUP`，键名同上（`xinfei.antom.client-id` 等）。Nacos 3.x 只能走 v3 `GET/POST /nacos/v3/admin/cs/config`，token 由 `POST /nacos/v1/auth/login` 取。注意 Nacos 里的私钥对所有有读权限的人可见，能不用就不用。

3. **重新打包并重启**
   - `xfjz-api`、`xfjz-trade`、`xfjz-orders-manager` 三个模块都动了，三个都要重打。
   - trade 启动必须带 `NACOS_ADDR / NACOS_NAMESPACE / NACOS_USERNAME / NACOS_PASSWORD` 四项，缺 namespace 会注册到默认空间导致网关 503。

4. **开开关再联调**
   - `xfjz_foundations.sys_config`：`pay.realEnabled=false → true`，`pay.realChannel=ANTOM`。
   - 不开总开关时订单走"沙箱直通"直接置已付款，根本到不了 Antom。
   - `pay.realChannel` 只放 ANTOM，避免把支付宝沙箱那边一起放开。

5. **公网回调**：`xinfei.antom.notify-url` 现在是内网 `http://192.168.20.88:11505/trade/open/notify/antom/1000003`，Antom 从公网推不进来。需要 cpolar/ngrok 之类的隧道，把地址换成隧道域名（路径保持不变，验签按 path 比对，网关没做 StripPrefix，`getRequestURI()` 与 Antom 签的 path 一致）。

## 六、和支付宝沙箱那条线的关系

两条线互不影响，共用同一套交易域状态机与回调落库逻辑：

- 支付宝沙箱走 `ALI_PAY` + `AliNativePayHandler`，回调 `/trade/open/notify/alipay/{enterpriseId}`。
- Antom 走 `ANTOM` + `AntomNativePayHandler`，回调 `/trade/open/notify/antom/{enterpriseId}`。
- MOCK（自建收银台）与 OFFLINE（线下收款）已在前面批次落地，`pay.realChannel` 可以同时只放一个渠道做单渠道联调。

## 七、下一步建议

按顺序做，每步都能独立验证：

1. 拉起 `192.168.20.88` 的中间件容器栈（MySQL / Nacos / Redis / RabbitMQ / Seata），确认 3306、8848 可连。
2. 执行第五节 1→2 两步（入库 + 写 Nacos 密钥）。
3. 打三个包、重启 trade 与 orders-manager，确认 11505/11504 在线。
4. 用一笔 1 分钱级别的测试单走 ANTOM：下单拿到 `normalUrl` → 浏览器打开托管收银台 → 沙箱付款 → 看 `antom_debug.log` 是否有 `notifyPayment` → 查 `trading` 单状态是否 `YJS` → 调退款接口验证 `paymentId` 反查与 `inquiryRefund`。
5. 全链路跑通后，再把 `pay.realChannel` 放宽到 `ALL`，支付宝沙箱与 Antom 各跑一遍回归。
