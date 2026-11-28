# 19 Sprint 3 施工单（次卡权益 · 零预付形态 · 合规落地）

> 版本：v1.0｜更新：2026-11-10｜状态：**未实施**｜配套：`15` 三、`17`（合规结论）、`13`（参数中心）
> **本轮最关键的一句话**：`17` 的结论是"先 B 后 A"。所以本轮**不做预付卡**，只做零预付的权益形态。`15` 三节里的 `card` / `card_use_log` / `card_refund` 三张表属方案 A，**本轮一张都不建**。

## 〇、范围与口径

### 0.1 本轮范围

| 做 | 不做（留给方案 A 或更晚） |
|---|---|
| 阶梯折扣权益（按历史消费定折扣档） | 预付储值卡（受 5000 元限额、存管 20%、备案约束） |
| 零预付次数包（认领额度、按次付费享折扣） | 卡余额、卡退款、卡转赠 |
| 计价链路接入（改单价，不是抵扣） | 自动扣款（签约代扣） |
| 合规落地清单（法务确认、文案审查、宣传合规） | 备案、存管开户、监管报送 |

**工作量**：后端 8 人日、前端 5 人日、测试 3 人日。

### 0.2 为什么必须绕开预付

一次性收全款再分次核销，无论叫"次卡""套餐"还是"权益包"，实质都是预付。`17` 已列明后果：单张记名卡 ≤5000 元、记名卡不得设有效期、退卡退至同名账户、预收余额不得超过上年主营收入、规模发卡需 30 日内备案并存管 20%。

对创业期项目，这不是"合规成本"，是**上线阻塞**。所以本轮的产品形态是：

> 用户不预先付钱给平台，只在每次服务时付当期款；"包"提供的是**价格权益**（折扣 + 免上门费 + 优先派单），不是资金账户。

### 0.3 术语定死（防止开发写成预付）

| 术语 | 含义 | 禁用说法 |
|---|---|---|
| 权益包 | 用户认领的折扣权益，包含额度与折扣率，**不含余额** | "充值"、"储值"、"预付"、"余额" |
| 额度 | 本包还可用几次折扣价，用完可续 | "剩余次数/卡内次数" |
| 折扣价 | 应用包权益后的单价 | "抵扣"、"扣款" |
| 续包 | 额度用完后重新认领 | "充值" |

C 端文案统一走这张表，运营改文案也要遵守（`19` 八·8.2 有文案审查项）。

## 一、任务卡总览

| 卡号 | 标题 | 依赖 | 产出 | 人日 |
|---|---|---|---|---|
| S3-A1 | 建 `service_pass` / `pass_usage` | 无 | 2 张表 + 配置 | 1 |
| S3-A2 | 阶梯折扣计算 `DiscountTierService` | A1 | 1 个服务 + 只读接口 | 2 |
| S3-A3 | 权益包认领 / 续包 / 查询 | A1 | 4 个接口 | 3 |
| S3-A4 | **计价链路接入**（先改单价、再算券） | A2、A3 | `CU-ORD` 金额公式改造 | 3 |
| S3-A5 | 运营台账与异常（额度与折扣不一致） | A3 | 2 个接口 | 1 |
| S3-F1 | C 端：权益中心 / 认领 / 下单页价格明细 | A3、A4 | 3 个页面 | 3 |
| S3-F2 | 运营端：权益包配置与台账 | A5 | 2 个页面 | 2 |
| S3-C1 | 合规落地（法务确认、文案审查、宣传合规） | — | 清单 + 结论 | 产品/法务 |

## 二、S3-A1 建表

归属：`xinfei-customer`（用户资产域），按 `user_id` 分片（与用户其他资产同库）。

```sql
CREATE TABLE service_pass (
  id              BIGINT PRIMARY KEY,
  user_id         BIGINT      NOT NULL,
  pass_code       VARCHAR(32) NOT NULL COMMENT '权益包编码，对应配置里的包定义',
  city_code       VARCHAR(32) NOT NULL,
  total_times     INT         NOT NULL COMMENT '总额度',
  used_times      INT         NOT NULL DEFAULT 0,
  discount_rate   DECIMAL(4,2) NOT NULL COMMENT '0.80 表示八折，落库时即冻结',
  freeVisitFee    TINYINT     NOT NULL DEFAULT 0 COMMENT '1免上门费',
  status          TINYINT     NOT NULL DEFAULT 1 COMMENT '1生效 2额度用完 3已过期 4已终止',
  expire_at       DATETIME    NULL COMMENT '到期时间；未设则为 NULL（不设有效期）',
  source          TINYINT     NOT NULL DEFAULT 1 COMMENT '1用户认领 2运营赠送 3活动发放',
  created_at      DATETIME    NOT NULL,
  updated_at      DATETIME    NOT NULL,
  KEY idx_user_status (user_id, status)
) COMMENT '服务权益包（零预付，无余额字段）';

CREATE TABLE pass_usage (
  id          BIGINT PRIMARY KEY,
  pass_id     BIGINT      NOT NULL,
  user_id     BIGINT      NOT NULL,
  order_id    BIGINT      NOT NULL,
  use_type    TINYINT     NOT NULL COMMENT '1核销额度 2取消回退 3运营调整',
  times_delta INT         NOT NULL COMMENT '核销为 -1，回退为 +1',
  before_times INT        NOT NULL,
  after_times  INT        NOT NULL,
  discount_applied DECIMAL(4,2) NULL COMMENT '本单实际应用的折扣率',
  created_at  DATETIME    NOT NULL,
  KEY idx_pass (pass_id),
  KEY idx_order (order_id)
) COMMENT '额度使用流水';
```

**两条设计红线**
1. `service_pass` **不得有 `balance_amount` / `gift_amount` 字段**。一旦有人加，就说明设计滑回预付卡了。
2. `pass_usage` 必须能复算出 `used_times`（`used_times = -Σtimes_delta where use_type in (1,3)`），对不上就告警。

### 2.1 配置 Key

```
marketing.pass.enabled=true
marketing.pass.maxActivePassPerUser=2
marketing.pass.allowMultiPassPerOrder=false
marketing.pass.remindThreshold=2
marketing.pass.expireRemindDays=15
marketing.pass.tier.rate.t1=0.95 / tier.rate.t2=0.90 / tier.rate.t3=0.85
marketing.pass.tier.threshold.t1=3 / t2=8 / t3=15   # 近12个月完成单量门槛
marketing.pass.tier.windowMonths=12
```

## 三、S3-A2 阶梯折扣

### 3.1 规则

```
近 12 个月已完成单量 N（只算 status=500 且无退款）
N >= t3 门槛 -> 0.85
N >= t2 门槛 -> 0.90
N >= t1 门槛 -> 0.95
否则        -> 1.00（无折扣）
```

- 阶梯折扣与权益包折扣**不叠加**，取**更优的那个**（`min(tierRate, passRate)`），不能"折上折"。
- 折扣只作用于**服务费**，不作用于上门费、材料费、加急费。
- 计算时机：下单页实时展示 + 下单时锁定（写 `biz_snapshot`），履约期间改配置不影响在途单。

### 3.2 接口

`GET /consumer/discount/my` → `{ tier, rate, nextTierRate, ordersToNextTier, windowMonths }`

**必须给"还差几单升档"**。只给当前折扣，用户没有动力复购；给出差距才有牵引（这是从 Urban Company 的收入保障设计里借的思路：让服务者/用户都看得见"再进一步能得到什么"）。

### 3.3 自测

| 用例 | 预期 |
|---|---|
| 近 12 月 2 单 | rate 1.00，提示"再 1 单享 9.5 折" |
| 近 12 月 9 单 | 0.90 |
| 有权益包 0.85 + 阶梯 0.90 | 取 0.85，不叠加 |
| 订单退款后 | 该单不计入 N（按月重算时排除） |

### 3.4 实际落地（2026-11-26，代码以此为准）

服务 `xfjz-orders-manager`（11504，context-path `/orders-manager`）。

| 项 | 落地 |
|---|---|
| 档位计算 | `DiscountTierServiceImpl`（orders-manager，数据本地）；纯档位模型抽到 `service/support/DiscountTiers`，单测覆盖边界/升档/开关/退款过滤 |
| C 端接口 | `GET /consumer/discount/my`（`ConsumerDiscountController`），登录取 `UserContext.currentUserId()`；未带身份头返回 400 |
| 内部接口 | `GET /orders-manager/inner/orders/discount/my?userId=`（供外部只读查询；下单链路不依赖它，走本地 service） |
| 下单锁价 | `OrdersCreateServiceImpl.placeOrder` 内按 `resolveRate(userId)` 算 `tier_rate/service_fee_after/applied_rate`，随单落库；**不写 biz_snapshot**（金额字段已独立成列） |
| 与权益包取优 | market `PassServiceImpl.apply` 内 `rate = min(tierRate, passRate)`，回传 `passRate/appliedRate/serviceFeeAfter`，orders 照此覆盖快照 |
| 无卡分支 | 阶梯折让直接落 `discount_amount = 服务费原价 - service_fee_after`，`real_pay = total_amount - discount` |
| 券门槛口径 | 券可用列表与核销基数均按「服务费折后 + 上门费」的折后小计判断（S3-A4 口径），不按原价 |
| 落库列 | `orders` 三库九分表 + `history_orders` 各加 `tier_rate/pass_rate/applied_rate/service_fee_after`（脚本 `sql/xfjz_order_tier_discount.sql`） |
| 参数中心 | `sys_config` 8 个 key：`marketing.pass.tier.enabled/windowMonths/threshold.t1~t3/rate.t1~t3`；开关关闭时 `my` 返回 `enabled=false, rate=1.0000` 且不查库 |

> ~~待产品拍板：C 端小程序无用户下单页，折扣查询接口无前端展示入口。~~
> **已落地（2026-11-27）**：新建独立 C 端工程 `xfjz-app-user`（uni-app + Vue3 + Vite，H5/小程序同构），与 `xfjz-app-uniapp`（师傅端）彻底分开。已联调通「登录 → 首页服务搜索 → 服务详情 → 确认订单」，下单页直接消费 `/consumer/discount/my`，真实展示「当前 10 折 / 再完成 N 单享 X 折」。金额明细含服务费、上门费（`ServeAggregationSimpleResDTO.visitFee`）、阶梯折让、实付。视觉令牌唯一真源为工程内 `src/styles/theme.scss`，规范见 `xfjz-app-user/DESIGN.md`。dev/test 环境用固定 code `__DEV_WX_CODE__` 走测试账号（见 `ILoginServiceImpl.isDevProfile`），prod 不受影响。同批补齐订单侧闭环：我的订单改滚动分页（后端只认 `sortBy` 游标，传 `pageNum/pageSize` 无效）+ 上拉加载更多；新增订单详情页（金额明细、服务/订单信息、待支付与待服务可取消）；下单页加购买数量步进（金额、券门槛同步重算）与预约时段选择（日期 + 建议上门窗口）。

## 四、S3-A3 权益包认领 / 续包

### 4.1 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/consumer/pass/list` | 我的权益包（含额度、折扣、到期） |
| POST | `/consumer/pass/claim` | 认领某 `passCode`（校验城市、上限、是否重复认领） |
| POST | `/consumer/pass/{id}/renew` | 续包（额度用完后重新认领，可换档） |
| POST | `/consumer/pass/{id}/terminate` | 终止（无在途单时允许） |
| GET | `/operation/pass/ledger` | 运营台账（按包、按城市、按状态） |

### 4.2 认领规则

1. **不收费**（本轮）。若未来要收开通费，必须重新过 `17` 的合规评估——**收一分钱预售服务，性质就可能变**。
2. 同一 `passCode` 每人同时最多 `maxActivePassPerUser` 个生效包。
3. 认领即写 `pass_usage(use_type=3, times_delta=0)` 作为"开户"痕迹？**不需要**——流水只记额度变化，开户不是额度变化。开户记在 `service_pass.created_at` + `source`。
4. 认领后 `discount_rate` **冻结在该包上**，运营后续调折扣不影响已认领的包。这是关键：否则用户会感觉"说好 8 折变成 9 折"。
5. 到期：若配置了 `expire_at`，到期置 `status=3`，剩余额度作废——**因为这里作废的是"折扣权益"，不是用户已付的钱**，所以不违反 `17` 的"不得过期作废"（那条约束的是预付资金）。但文案仍不能说"过期作废"，要说"权益已结束，可重新认领"。

### 4.3 自测

| 用例 | 预期 |
|---|---|
| 认领 10 次 8 折包 | `service_pass` 1 条，`used_times=0` |
| 再认领同 code | 被拒（已达上限） |
| 运营把折扣从 0.80 调到 0.85 | 已认领的包仍 0.80；新认领的 0.85 |
| 额度用尽 | `status=2`，C 端提示"续包继续享折扣" |
| 到期 | `status=3`，文案"权益已结束"而非"已作废" |

## 五、S3-A4 计价链路接入（**本轮技术风险最高**）

### 5.1 金额公式改造

现状（`05 CU-ORD-004` 的金额计算，本节将其修订为两步）：`实付 = 服务费 + 上门费 + 加急费 − 券优惠`（本期无卡抵扣、无余额——零预付方案）。

本轮改为**两步计算**，顺序不能颠倒：

```
第 1 步：改单价
  服务费折后 = 服务费 × min(阶梯折扣, 权益包折扣)
  上门费折后 = freeVisitFee==1 ? 0 : 上门费
第 2 步：算优惠
  小计 = 服务费折后 + 上门费折后 + 加急费 + 材料费
  券优惠 = 按"小计"判断门槛与计算（不是按原价）
  实付 = 小计 - 券优惠
```

### 5.2 必须定死的一条口径

**券的满减门槛按折后小计判断，不按原价。** 否则会出现"折后 80 元却满足满 100 减 20"的矛盾，且用户会认为平台在骗人。这一条要写进 `08` 的券规则（`08` 现有描述按原价判断，需同步修订，见 5.4）。

### 5.3 计价明细必须落库

`orders` 的金额字段旁新增（或复用 `biz_snapshot`）：
```
origin_service_fee / tier_rate / pass_rate / applied_rate
service_fee_after / visit_fee_after / coupon_amount / pay_amount
```
**不允许只落最终 `pay_amount`**——否则退款、结算、对账全都算不出来，也无法解释"为什么这单是 76 元"。

### 5.4 需要同步修订的文档

- `08` 的券可用规则："按订单原价判断门槛" → "按折后小计判断门槛"；
- `05 CU-ORD-004` 的金额计算：两步算法已直接补入该节（含券门槛按折后价的口径）；

### 5.5 自测（必须逐笔核对金额）

| 用例 | 原价 | 权益 | 券 | 预期实付 |
|---|---|---|---|---|
| 无权益 | 100 | — | — | 100 |
| 8 折包 | 100 | 0.80 | — | 80 |
| 8 折包 + 满 80 减 15 | 100 | 0.80 | 满80减15 | 65 |
| 8 折包 + 满 100 减 20 | 100 | 0.80 | 满100减20 | **80（券不满足门槛，不叠加）** |
| 阶梯 0.90 + 包 0.85 | 100 | 取 0.85 | — | 85 |
| 免上门费包 | 100+20 上门 | 0.80 + 免上门 | — | 80 |

最后一行是关键：**上门费打折后再免，不能重复减免**（先按 0.8 折到 16 元，再免掉，结果仍是 80）。开发最容易在这里写成"80 + 0" 或 "80 + 16"。

## 六、S3-A5 运营台账

### 6.1 施工单设计（保留）

`GET /operation/pass/ledger`（按城市/包/状态筛选）、`GET /operation/pass/{id}`（某用户包的额度流水）

异常监控：
- `used_times` 与 `pass_usage` 复算不一致 → 告警（**账实不一致优先级最高**）；
- 同一 `order_id` 存在多条 `use_type=1` 的核销 → 重复核销告警；
- 用户同时生效包数 > 上限 → 数据异常告警。

### 6.2 实际落地（2026-11-26，代码以此为准）

服务 `xfjz-market`（11510，context-path `/market`），表 `pass_user` / `pass_write_off`：

| 接口 | 说明 |
|---|---|
| GET `/market/operation/pass/ledger` | 台账分页；筛选 `userId` / `templateId` / `status`（0可用 1已用完 2已过期 3已作废），三参可空 |
| GET `/market/operation/pass/{id}/records` | 某张卡的核销/回退流水，按 id 倒序 |

返回字段：`userId / templateName / totalCount / usedCount / remainCount / discountRate / freeVisitFee / expireTime / status / abnormal / createTime`。

- **异常判定已实现**：`abnormal = (pass_write_off 中 is_rollback=0 的条数) != (totalCount - remainCount)`，页面「校验」列显示「额度不一致」。
- **重复核销**：由唯一键 `uk_pass_orders(pass_user_id, orders_id)` 兜住——同一单对同一张卡只能有一行，重复插入即失败；回退是 `update is_rollback=1`，不新增行。当前没有独立的「重复核销告警」埋点。
- **未实现**：按城市筛选（库表无城市维度）、「生效包数超上限」告警。两者都需先有上限口径（见 21）。

## 七、S3-C1 合规落地清单（不写代码，但必须做）

### 7.1 三件必须完成的事

| 项 | 负责 | 产出 | 判定标准 |
|---|---|---|---|
| 主体与业务性质书面结论 | 法务 | 一页结论：本轮权益形态是否构成单用途预付卡 | 明确写"不构成"，并说明理由（不预收、无余额、额度非资金） |
| 文案与宣传审查 | 产品 + 法务 | 全部 C 端文案清单过审 | 无"充值/储值/预付/余额/过期作废/售出不退"；宣传页不得暗示"先买后用" |
| 合同条款更新 | 法务 | 权益包服务条款 | 写明"权益为价格优惠，不构成预付款；额度不兑付现金；可终止" |

### 7.2 宣传红线（运营最容易踩）

- ❌ "充值 2000 送 200"（这是储值）
- ❌ "买 10 次立减 20%，一年内用完"（暗示预购 + 设有效期）
- ❌ "余额可退"（有余额就意味着有预付款）
- ✅ "开通服务包，每次下单享 8 折，额度用完可续"

### 7.3 若未来要切方案 A（预付卡）

必须先完成 `17` 4.2 的 8 项前置（备案、存管、限额、退卡、留存 5 年等），并新建 `card` 系列表。**在拿到备案回执前，不得用任何形式预收**。这条写进本轮验收。

## 八、前端

| 页面 | 要点 |
|---|---|
| 权益中心 | 当前折扣档、距下一档差几单；我的包（额度、折扣、到期） |
| 认领页 | 明确写"不收费，仅享折扣"，不得出现"支付"字样 |
| 下单页价格明细 | 逐行展示：原价 → 权益折扣（-X）→ 券（-Y）→ 实付；**必须能点开看每一行的计算依据** |
| 运营台账 | 额度、核销流水、异常标记 |

## 九、验收

- `AC-S3-001` 全项目不存在 `balance_amount`、`gift_amount`、`card_refund` 等预付字段与表（代码扫描通过）。
- `AC-S3-002` 认领权益包不产生任何支付单；`trading` 表无对应记录。
- `AC-S3-003` 8 折包 + 满 100 减 20 券：券不生效，实付 80，页面说明"未达券门槛"。
- `AC-S3-004` 权益折扣作用于服务费，上门费按包权益单独免，不重复减免。
- `AC-S3-005` `used_times` 与流水复算一致，误差 0。
- `AC-S3-006` 运营调折扣后，已认领包不受影响。
- `AC-S3-007` 取消订单后额度回退，流水记 `use_type=2`。
- `AC-S3-008` 全部阈值（折扣率、门槛、上限）来自配置中心，改后 5 秒生效。
- `AC-S3-009` 文案审查通过，无预付类表述。
- `AC-S3-010` 法务书面结论归档，结论为"不构成预付卡"（若结论相反，本轮功能不得上线）。

## 十、回滚

| 改动 | 开关 |
|---|---|
| 权益包整体 | `marketing.pass.enabled=false`，入口隐藏；已认领的包保留但下单不再应用折扣 |
| 阶梯折扣 | `marketing.pass.tier.enabled=false`，回落原价 |
| 计价两步算法 | 保留"原价一步算"的旧分支，用 `order.pricing.twoStep=true/false` 切换（**两个分支都要有单测**） |

> 计价改造是本轮唯一影响主链路的改动，必须有"新旧算法结果比对"的灰度手段：同一批订单双算，差异 > 0 即告警。

## 十一、实现偏差登记（2026-11-26 对齐）

本文是施工单（设计稿）。落地时做了取舍，**代码与本文不一致处以下表为准**：

| 项 | 施工单 | 实际落地 |
|---|---|---|
| 归属服务 | `xinfei-customer`（用户资产域，按 user_id 分片） | `xfjz-market`（11510，库 `xfjz_market`） |
| 表 | `service_pass` / `pass_usage` | `pass_template`（模板）/ `pass_user`（持有）/ `pass_write_off`（核销流水） |
| 额度字段 | `total_times` / `used_times` / `times_delta` | `total_count` / `remain_count`（已用 = 总 - 剩）；流水只有 `is_rollback` 标记 |
| 状态枚举 | 1生效 2用完 3过期 4终止 | 0可用 1已用完 2已过期 3已作废 |
| 折扣来源 | 认领时冻结 + 阶梯折扣取优 | 发放时从模板快照 `discount_rate`；阶梯折扣（S3-A2）已接入下单链路（2026-11-26），market 内核销时 `min(阶梯, 包)` 取优并回传快照 |
| 台账路径 | `/operation/pass/{id}` | `/operation/pass/{id}/records` |
| C 端接口 | `/consumer/pass/` 下 list/claim/renew/terminate | 只有 `GET /consumer/pass/list`；认领改为运营手动发放，renew/terminate 未做（支付暂缓） |
| 运营端页面（S3-F2） | 权益包配置与台账 2 个页面 | `src/pages/coupon/passList/index.vue` 单页两视图（模板与发放 / 持有台账），台账面板在 `components/LedgerPanel.vue` |

> 另：表名、账号、Nacos 空间已在 2026-11-25 统一为 `xfjz` 口径（见 AGENTS.md 第一节），本文若出现旧名以 AGENTS.md 为准。
