# 20 Sprint 4 施工单（结算工资 · 准入升级）

> 版本：v1.1｜更新：2026-11-23｜状态：**部分落地（A1–A4；A5 待）**｜配套：`15` 九/十、`13`、`09`
> **本施工单包含两个必须先定死的口径**：结算"做账不做钱"、佣金率"只有一处真源且存小数"。这两条错了，后面全是返工。

## 〇·补、现状盘点（2026-11-23 代码实测，立项基线）

| 项 | 现状 | 落地动作 |
|---|---|---|
| 结算单/明细 | 代码与 SQL 均无 `settlement`、`settlement_item`；仅 `orders_serve.settlement_status` 旧字段（0 不可结算/1 待结算/2 完成） | S4-A1 建两表（归 `xinfei-trade`），旧 `settlement_status` 由新流程接管 |
| 佣金率配置 | `ConfigKeyDefinition` 已登记 `commission.staff.rate`(0.15)、`commission.institution.rate`(0.10)、`commission.useNewSource`；券分摊 4 项 key 本轮补登记 | S4-A2 业务代码改读配置；遗留 DTO 百分数字段下线 |
| 券分摊参数 | `commission.couponShare.platformCouponRate/institutionCouponRate/capByCommission/carryForward` 已入枚举（2026-11-23） | 结算 Job 读支付时快照，不读当前配置 |
| 遗留 DTO | `RegionServeInfoResDTO`/`RegionBusinessSettingReqDTO` 的 `Double institutionStaffCommissionRate/serveStaffCommissionRate` 仍在；`RegionUtils.calculateCommissionRate` 做 `/100` 折算 | S4-A2 标 `@Deprecated`，仅迁移脚本调用；业务代码禁读 |
| 快照字段 | `biz_snapshot` 尚无 `coupon_paid`/`coupon_issuer`/`coupon_share_rate` | S4-A3 前先按分片库逐库 ALTER（见 4.5 红线） |
| 收款账户/发票 | 未开始（`21 C-2`）；本期线下转账 + 回填凭证，不做自动代付 | 上线前由财务补账户与发票规则；不阻塞做账流程开发 |
| 提现/多级分销/跨主体分账 | 无，本期不做 | 后续独立立项 |

**落地顺序建议**：A1 建表 → A2 佣金率配置接入 + 遗留字段下线 → A3 生成 Job（含快照字段补丁）→ A4 确认/异议/打款接口 → A5 已结算退款负项钩子。准入 B 组与结算 A 组可并行。

## 〇、范围与口径

### 0.1 本轮范围

| 做 | 不做 |
|---|---|
| 结算单生成（按周期）、机构确认/异议、打款登记 | 自动代付/批量打款（需支付通道与代付资质） |
| 佣金率正式入配置中心，废弃遗留 DTO 字段 | 多级分销、跨主体分账 |
| 准入：三关考试、材料有效期管理、健康证到期停接单 | 第三方背景调查对接 |
| 前 3 单新手抽检 | 服务者等级体系（与分层池合并做） |

**工作量**：后端 15 人日、前端 6 人日、测试 5 人日。

### 0.2 口径一：结算"做账不做钱"

本期**不做**自动打款。理由很实在：自动代付需要支付通道的代付产品、企业资质审核、资金归集与合规评估，周期以月计；而结算单本身（金额算对、双方确认、留痕）已经能解决当前 90% 的纠纷。

所以流程是：

```
生成结算单 → 机构/个体在线确认（或提异议）
→ 运营导出"付款清单"（含账户信息，脱敏展示）
→ 线下银行转账
→ 回填"付款凭证号 + 付款时间 + 操作人"
→ 状态：已打款 → 归档
```

系统必须能回答三个问题：**这期该付多少、为什么是这个数、付了没有**。这就是本期目标。

### 0.3 口径二：佣金率只有一处真源，且存小数

现状有个坑：`09` 已核实 `config_region` 的 8 个字段里**没有佣金率**；佣金率只存在于遗留 DTO（`RegionBusinessSettingReqDTO` / `RegionServeInfoResDTO` 的 `Double` 字段 `institutionStaffCommissionRate`、`serveStaffCommissionRate`），而 `RegionUtils.calculateCommissionRate` 会做 `/100` 折算——**同一份配置在不同代码路径上被解释成 15 和 0.15 两种值**。

这是典型的"看起来能用、算起来差 100 倍"。

本轮定死：
- 新配置一律存**小数**：`0.15` = 15%，**不做任何 /100 折算**；
- 遗留 DTO 的百分数字段只允许出现在迁移脚本里，业务代码**不得再读**；
- 结算单落库存 `commission_rate`（小数，4 位）与 `commission_amount`（绝对值），**两者必须能互算**（`amount ≈ gross × rate`，误差 ≤ 0.01）。

## 一、任务卡总览

| 卡号 | 标题 | 依赖 | 产出 | 人日 |
|---|---|---|---|---|
| S4-A1 | 建 `settlement` / `settlement_item` | 无 | 2 张表 | 1 |
| S4-A2 | 佣金率入配置中心（含遗留字段下线） | A1 | `commission.*` Key + 迁移脚本 | 3 |
| S4-A3 | 结算生成 Job（口径 + 幂等） | A1、A2 | 1 个 Job | 4 |
| S4-A4 | 确认 / 异议 / 打款登记 | A3 | 5 个接口 | 3 |
| S4-A5 | 已结算后退款的负项处理 | A3、`07` | 退款钩子 | 2 |
| S4-B1 | 建 `provider_cert_material` / `cert_exam` / `cert_exam_record` | 无 | 3 张表 | 1 |
| S4-B2 | 材料有效期管理（健康证到期） | B1 | 1 个 Job + 1 个接口 | 3 |
| S4-B3 | 考试与三关准入 | B1 | 3 个接口 | 3 |
| S4-B4 | 前 3 单新手抽检 | B3、`16` | 抽检标记接入 | 2 |
| S4-F1 | 机构端：结算单列表/详情/确认/异议 | A4 | 3 个页面 | 3 |
| S4-F2 | 服务者端：我的收入与结算单 | A4 | 2 个页面 | 2 |
| S4-F3 | 运营端：结算管理/付款清单/准入审核 | A4、B3 | 3 个页面 | 3 |
| S4-F4 | 服务者端：证照与考试 | B3 | 2 个页面 | 1 |

## 二、S4-A1 建表（`xinfei-trade`）

```sql
CREATE TABLE settlement (
  id                BIGINT PRIMARY KEY,
  settlement_no     VARCHAR(32) NOT NULL COMMENT 'JS+subjectId+周期，可读可追溯',
  subject_id        BIGINT      NOT NULL,
  subject_type      TINYINT     NOT NULL COMMENT '2个体 3机构',
  city_code         VARCHAR(32) NOT NULL,
  period_start      DATE        NOT NULL,
  period_end        DATE        NOT NULL,
  order_count       INT         NOT NULL DEFAULT 0,
  gross_amount      DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '折后小计合计（佣金基数）',
  commission_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  refund_amount     DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '本期扣回的退款（正数表示扣）',
  penalty_amount    DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '违规罚金',
  adjust_amount     DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '人工调整，需原因',
  net_amount        DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '应结金额',
  status            TINYINT     NOT NULL DEFAULT 1 COMMENT '1待生成 2待确认 3已确认 4已打款 5已归档 6有异议',
  confirm_at        DATETIME    NULL,
  confirm_by        VARCHAR(64) NULL,
  pay_at            DATETIME    NULL,
  pay_voucher       VARCHAR(128) NULL COMMENT '线下付款凭证号',
  pay_operator      VARCHAR(64) NULL,
  dispute_reason    VARCHAR(512) NULL,
  created_at        DATETIME    NOT NULL,
  updated_at        DATETIME    NOT NULL,
  UNIQUE KEY uk_subject_period (subject_id, subject_type, period_start, period_end),
  KEY idx_status (status)
) COMMENT '结算单';

CREATE TABLE settlement_item (
  id              BIGINT PRIMARY KEY,
  settlement_id   BIGINT      NOT NULL,
  order_id        BIGINT      NOT NULL,
  serve_id        BIGINT      NULL,
  item_type       TINYINT     NOT NULL COMMENT '1订单收入 2退款扣回 3罚金 4人工调整',
  gross           DECIMAL(12,2) NOT NULL DEFAULT 0,
  commission_rate DECIMAL(6,4) NOT NULL DEFAULT 0,
  commission      DECIMAL(12,2) NOT NULL DEFAULT 0,
  net             DECIMAL(12,2) NOT NULL DEFAULT 0,
  remark          VARCHAR(255) NULL,
  created_at      DATETIME    NOT NULL,
  KEY idx_settlement (settlement_id),
  KEY idx_order (order_id)
) COMMENT '结算单明细';
```

**红线**：`settlement_item` 是**对账唯一依据**。`settlement` 的 5 个汇总金额必须能由 `settlement_item` 按 `item_type` 求和复算，误差 0；对不上就拒绝生成结算单并告警，**不允许"先出单再手工调平"**。

### 2.1 结算单号

`JS{subjectType}{subjectId 后6位}{periodStart yyyyMMdd}`，例如 `JS320487120261103`。可读、可对账、客服一眼能查。

## 三、S4-A2 佣金率入配置中心

### 3.1 Key 设计（沿用 `13` 的分层）

```
commission.staff.rate=0.15          # 个体默认
commission.institution.rate=0.10    # 机构默认
commission.settle.minAmount=1.00    # 低于此金额不生成结算单，累积到下期
```

城市级覆盖：`scope_type=CITY, scope_value={cityCode}`（如 `city:420100` 武汉 0.12）。**服务项级暂不做**，避免配置过深难以解释。

### 3.2 迁移与下线

> **落地进度（2026-11-23）**：第 2~4 项已完成——trade 侧 `CommissionConfigReader` 经 `SysConfigApi` 读 `commission.staff.rate`/`commission.institution.rate`（小数，误配 >1 回退兜底并告警）；`RegionUtils.calculateCommissionRate` 与两个遗留 DTO 的百分数字段已标 `@Deprecated`。第 1 项（百分数→小数迁移脚本）与第 5 项（上线后 20 城比对）随上线前数据迁移执行。

1. 新增配置项，把现有 DTO 里的百分数（如 `15`）转成小数（`0.15`）写入 `sys_config`；
2. 业务代码改读 `ConfigService.getDecimal("commission.staff.rate", cityCode)`；
3. `RegionUtils.calculateCommissionRate` 标记 `@Deprecated`，**只允许迁移脚本调用**；
4. 遗留 DTO 字段加 `@Deprecated` 注释并禁止前端展示；
5. 上线后跑一次比对：随机 20 个城市，新配置值 × 100 应等于旧 DTO 值（证明换算正确）。

### 3.3 自测

| 用例 | 预期 |
|---|---|
| 无城市覆盖 | 取全局 `0.15`，结算单佣金 = 100 × 0.15 = 15 |
| 城市覆盖 0.12 | 20 元佣金 |
| 误配成 `15`（百分数） | 校验拦截：`rate > 1` 直接拒绝保存（**这就是防 100 倍错误的那道闸**） |
| 旧 DTO 与新配置并存 | 只读新配置，日志无 /100 折算 |

## 四、S4-A3 结算生成 Job

### 4.1 计入条件（全部满足才进结算）

```
1. orders.status = 500 已完成
2. 完成时间在 [period_start, period_end]
3. 距完成 >= settle.afterSaleDays（默认 3 天），避开售后期退款
4. 不在退款流程（refund_status != 1 退款中）
5. 未在历史结算单中出现（幂等，靠 uk 唯一键 + item 唯一校验）
```

### 4.2 佣金基数（**必须定死，否则机构天天来吵**）

```
gross = 原价小计 = 服务费原价 + 上门费原价 + 加急费 + 材料费   // 与 21 FZ-08 一致：佣金按原价
commission = gross × commission_rate
```

- **券优惠不计入 gross**：任何券、活动补贴都不得减少服务者的佣金基数（`gross` 只认原价构成）；
- 券由谁承担，**不是一个策略选择题，而是一个可配参数**：`commission.couponShare.*`。默认平台券由平台全额承担（比例为 0），机构券由机构全额承担（比例为 1.0）；需要某机构共担平台券，就把该机构的分摊比例从 0 调成 20%，**不需要改代码、不需要两套逻辑**；
- 若机构承担部分券，必须在 `settlement_item` 里单列 `item_type=6 券分摊`，**不能混进 gross**（结构位置已在 4.5 留好）；
- 上门费计入 gross（它是服务者收入的一部分），19 的"免上门费"权益由平台补贴，因此免掉的部分**仍按原价计入 gross 并单列补贴**（否则服务者会因平台做活动而少收钱，这是最容易引发集体投诉的点）。

> **为什么不能只做一个"总分摊比例"**：平台券和机构券的经济含义是相反的——平台券是平台获客成本，机构券是机构自己的营销预算。用一个比例管两类券，必然一边改对、一边改错。所以按**券发行方**分两个参数，各自可独立覆盖。

### 4.3 分摊参数与计算（以本段为准）

**参数定义**（4 层作用域，优先级 `活动 > 机构 > 城市 > 平台`）：

| Key | 默认 | 含义 |
|---|---|---|
| `commission.couponShare.platformCouponRate` | 0 | **平台券**中由机构承担的比例。0 = 平台全额承担 |
| `commission.couponShare.institutionCouponRate` | 1.00 | **机构券**中由机构承担的比例。1.00 = 机构全额自担 |
| `commission.couponShare.capByCommission` | true | 分摊额不得超过本单佣金，超出部分归平台 |
| `commission.couponShare.carryForward` | true | 分摊后机构应结为负时结转下期，不立即扣款 |

**作用域**：`global` / `city:{cityCode}` / `institution:{id}` / `activity:{id}`。其中 `institution:{id}` 是新增 scope（见 `13` 二节补充），用于"这家机构分摊 30%、那家 0%"这类差异化设置。

**计算**：

```
origin        = 服务费原价 + 上门费原价 + 加急费 + 材料费
commission    = origin × commission_rate              // 不受券影响
couponPaid    = 券实际抵扣额（不是券面额，门槛券可能只抵一部分）
couponShare   = round(couponPaid × shareRate, 2, RoundingMode.DOWN)  // 向下取整到分（FZ-07）；shareRate 取自支付时快照
couponShare   = min(couponShare, commission)          // capByCommission=true 时
platformSubsidy = couponPaid - couponShare            // 平台实际承担的券
net(服务者)   = origin - commission - 退款扣回 - 罚金 + 调整   // 与分摊无关，永远不变
机构侧        = 原机构应结 - couponShare（item_type=6 负项）
```

**5 条红线**：

1. **比例必须在支付成功时快照进 `biz_snapshot`**（`coupon_share_rate`、`coupon_paid`、`coupon_issuer`），结算时读快照、**绝不读当前配置**。否则机构昨天 0%、今天被改成 30%，历史订单被追溯扣款，这是最典型的投诉来源。
2. **`couponShare` 绝不进 `gross`**：它只影响机构结算，不影响服务者佣金基数。
3. **`couponShare <= commission`**：不能出现"为一单 80 元的券，从机构 12 元佣金里扣 80 元"这种倒贴。超出的部分由平台承担。
4. **机构应结因分摊变负 → 结转下期负项**，不触发即时扣款（避免扣穿机构账户、导致无法继续接单）。
5. **券发行方必须落库**（`coupon.issuer_type`：1 平台 / 2 机构），不能靠猜测。发行方缺失时按"平台券"处理并告警。

`settlement` 的 `platform_subsidy` 口径随之明确为：**券与权益中由平台承担的部分**（即 `Σ(couponPaid - couponShare)` + 权益折扣额 + 免上门费额），不含机构分摊部分。

财务核对两个数：`营销投入` = 优惠总额；`资金缺口` = 优惠总额 − 因折扣少收的佣金。两者都要能算出来。

用户实付少了，但服务者收入不变，差额由平台或机构按参数分担——默认是平台全额承担，要共担就改一个数字，这是可持续且可运营的做法。

### 4.4 幂等

- `settlement` 的 `uk_subject_period` 保证同一主体同一周期只有一张；
- Job 生成前先查是否已存在，存在则跳过；
- 多实例并发用 Redis 锁 `settle:{subjectId}:{period}`，TTL 30 分钟。

### 4.5 表结构补丁（在上文 DDL 基础上执行）

```sql
ALTER TABLE settlement
  ADD COLUMN platform_subsidy DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '平台承担的优惠额（券+权益+免上门费中平台承担部分）',
  ADD COLUMN coupon_share DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '本单机构承担的券分摊额合计',
  ADD COLUMN carry_forward DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '结转下期的负项（负值）';
ALTER TABLE settlement_item
  MODIFY COLUMN item_type TINYINT NOT NULL COMMENT '1订单收入 2退款扣回 3罚金 4人工调整 5平台补贴 6券分摊';

-- 券分摊必须在支付时快照，故 biz_snapshot 增 3 字段
-- 【修正 2026-11-25】实测 biz_snapshot 是状态机通用快照表（biz_data 存 JSON），并无固定业务列；
-- 不应执行下列 ALTER。三个字段改为 OrderSnapshotDTO 的属性写入 biz_data（见 06 方案 §四）。
ALTER TABLE biz_snapshot
  ADD COLUMN coupon_paid DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '券实际抵扣额',
  ADD COLUMN coupon_issuer TINYINT NOT NULL DEFAULT 1 COMMENT '券发行方 1平台 2机构',
  ADD COLUMN coupon_share_rate DECIMAL(5,4) NOT NULL DEFAULT 0 COMMENT '支付时快照的机构分摊比例';
```

> **`biz_snapshot` 是分片表**（`db_shard_id % 3`），一条 `ALTER` 只改命中库的物理表，必须按 `actual-data-nodes` 逐库执行（同 `16` S1-A1 的红线）。漏一个库，该库订单结算时读不到 `coupon_share_rate`，会按 0 分摊——静默算错，查账时才发现。
>
> **该红线对 JSON 快照同样成立**：三字段落在哪个分片的快照行里，取决于下单时的 `db_shard_id`；结算读取必须回原分片取，不能跨库聚合。

### 4.6 A3 本期落地状态（2026-11-23）

**已落地（trade + orders 链路，离线全量编译 BUILD SUCCESS）：**

- orders 侧扫描：`GET /inner/orders-serve/pendingSettle`，口径 `serve_status=3 服务完成`、`settlement_status≠2`、`real_serve_end_time ≤ now−afterSaleDays`、`serve_provider_id>0`，按完结时间升序分批；
- trade 侧 `SettlementService.generateSettlements()`：开关 `settle.enabled` 关闭即跳过；批量回查订单过滤 `orders_status=500`、`refund_status≠1 退款中`；按主体（id+类型）聚合，周期读 `settle.cycle`（WEEK / HALF_MONTH / MONTH，默认半月）；
- 计算：`gross` 取订单原价小计 `totalAmount`（缺失回退单价×数量，再缺失回退服务单金额）；`commission=gross×rate`（佣金率读参数中心，>1 拦截回退兜底）；`net=gross−commission`；
- 幂等：唯一键 `uk_subject_period` 前置查重 + Redis 公平锁 `settle:{subjectId}:{period}`（TTL 30 分钟），拿锁后二次查重；
- 红线复算：结算单 `gross/commission/net` 必须与明细求和一致（误差 0），对不上抛异常拒绝出单；
- 低于 `settle.minAmount`（默认 1.00）累积下期；出单同事务落 `settlement` + `settlement_item`；成功后 Feign 回写服务单 `settlement_status=2`（回写失败仅告警，待补偿兜底）；
- Job 入口：`TradeJob.settlementJob`（`@XxlJob("settlementJob")`）。

**本期暂未接入（留 A5 / 后续，代码中负项字段置 0）：**

- 券分摊（`item_type=6`）、平台补贴（`item_type=5`）、退款扣回（`item_type=2`）、罚金（`item_type=3`）、人工调整（`item_type=4`）；
- `biz_snapshot` 三快照字段（`coupon_paid`/`coupon_issuer`/`coupon_share_rate`）DDL 与读取未补，故本期佣金基数不做券分摊追溯；
- 已归档历史订单（orders-history 库）当前回查不到时跳过并告警，未做跨库兜底。

## 五、S4-A4 确认 / 异议 / 打款登记

### 5.1 接口

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/agency/settlement/list` | INSTITUTION | 本机构结算单 |
| GET | `/agency/settlement/{id}` | INSTITUTION | 明细（逐单可展开） |
| POST | `/agency/settlement/{id}/confirm` | INSTITUTION | 确认金额 |
| POST | `/agency/settlement/{id}/dispute` | INSTITUTION | 提异议（必填 `reason` + 至少指一条 `itemId`） |
| GET | `/worker/settlement/list` | WORKER | 个体收入 |
| GET | `/operation/settlement` | OPERATION | 运营列表 |
| POST | `/operation/settlement/{id}/pay` | OPERATION | 回填凭证号/时间/操作人 |
| POST | `/operation/settlement/{id}/adjust` | OPERATION | 人工调整（必填原因，生成 `item_type=4`） |
| POST | `/operation/settlement/{id}/archive` | OPERATION | 归档（仅已打款可归档） |

### 5.2 状态机

```
1 待生成 → 2 待确认 →（确认）3 已确认 →（打款）4 已打款 →（归档）5 已归档
                  └（异议）6 有异议 →（运营处理）2 待确认
```

**锁定规则**：`3 已确认` 之后金额不可改；要改只能作废重开（`6 有异议` → 运营调 `adjust` → 重新确认）。**禁止直接 update 金额**。

### 5.3 打款登记校验

- 必填 `pay_voucher`（凭证号）、`pay_at`、`pay_operator`；
- 打款金额必须等于 `net_amount`（差 1 分都拒绝，防"四舍五入手填"）；
- 同一 `pay_voucher` 不允许重复使用（防一张凭证核销多单）。

### 5.4 异议处理

机构提异议 → 状态 6 → 运营在 3 个工作日内处理 → 处理结果二选一：
- 认错：调 `adjust` 后回到待确认；
- 不认：写 `dispute_reason` 回复 + 附件，机构可再次确认或升级到客服。

### 5.5 A4 本期落地状态（2026-11-23）

**已落地（trade 三端控制器 + Service，离线全量编译 BUILD SUCCESS）：**

- 机构端 `AgencySettlementController`：`GET /agency/settlement/list` 分页、`GET /agency/settlement/{id}` 表头+明细、`POST /agency/settlement/{id}/confirm` 确认、`POST /agency/settlement/{id}/dispute` 提异议；
- 个体端 `WorkerSettlementController`：`GET /worker/settlement/list` 分页；
- 运营端 `OperationSettlementController`：`GET /operation/settlement`（可按 `status`/`subjectType` 筛选）、`POST /operation/settlement/{id}/pay` 打款登记、`POST /operation/settlement/{id}/adjust` 人工调整、`POST /operation/settlement/{id}/archive` 归档、`POST /operation/settlement/{id}/dispute/resolve` 异议处理；
- 状态机：待确认(2)/有异议(6) → 确认 → 已确认(3)；已确认 → 打款 → 已打款(4)；已打款 → 归档 → 已归档(5)；异议 6 → 运营认错回待确认(2)，不认保留 6 并写回复；
- 校验红线：确认/详情/异议按登录主体 id+类型做归属校验，防越权；打款三必填（凭证号/时间/操作人）+ 金额等于 `net_amount`（差 1 分拒绝）+ 凭证号全表去重；异议必填 `reason` 且至少一条归属本单的明细；调整仅待确认/有异议单可做，生成 `item_type=4` 明细并回写 `adjust_amount`/`net_amount`，已确认及之后禁止改金额；归档仅已打款单；
- 事务：表头更新与调整明细追加走独立事务组件 `SettlementPersister`，规避自调用 `@Transactional` 失效。

**本期暂未接入：**

- 异议附件上传（当前仅文本 `dispute_reason`）；运营 3 个工作日 SLA 超时提醒未做；
- 个体端确认/异议/详情端点（施工单 §5.1 个体侧仅列列表；如需个体在线确认，随 F2 页面补）；
- 打款资金通道与收款账户信息（本期做账不做钱，线下转账回填凭证）。

## 六、S4-A5 已结算后退款（负项）

`07` 的退款成功后发事件，本域监听：

```
if (订单已进入某结算单 && 该结算单 status in (3,4,5)) {
    在下期结算单生成时插入 item_type=2，金额为扣回额（正数表示扣）
} else {
    当期退款直接从 gross 中排除（订单不进结算）
}
```

**关键**：不能"回头改已归档的结算单"——已打款的钱追不回来，只能下期扣。这是财务常识，但代码里最容易写成 `update settlement set net_amount = net_amount - x`。

退款扣回额 = 该单已结算的 `net`（服务者实际拿到的部分），不是用户退款额（用户退款含平台佣金部分，佣金由平台退）。

### 6.1 落地实现（S4-A5，GAP-SET-001）

- **监听**：trade 侧独立队列 `xinfei.queue.trade.settlement.refund.deduct`，同订阅 `xinfei.exchange.topic.trade` 的 `REFUND_UPDATE_STATUS`；仅退款成功（code=2）触发，退款中/失败忽略；与 orders 侧回写队列互不影响。
- **登记表** `settlement_refund_hold`：退款成功先登记，记录 `order_id/serve_id/subject_id/subject_type/city_code/deduct_amount/source_settlement_id/status/refund_no`；`status` 0 待扣回 / 1 已入下期结算单；同订单幂等，重复回调不重复入账。
- **入账口径**：仅当订单在历史结算单中存在 `item_type=1` 收入明细、原结算单状态 ∈(3,4,5) 才登记；扣回额取原明细 `net`（下限 0）。未出单的退款由出单环节直接从 gross 排除，不进登记表。
- **聚合**：结算 Job 出单后调 `applyPendingRefundDeductions()`，按主体聚合待扣回项：同主体同周期已有结算单则追加 `item_type=2` 负项并回写 `refund_amount/net_amount`；否则新建仅含负项的待确认单。**不回头改 3/4/5 原单**；明细 `refund_source_order_id` 记录来源订单做幂等防重。
- ~~**本轮阻塞（缺数据，未编造计算）**：券分摊 `item_type=6`、平台补贴 `item_type=5`、`biz_snapshot` 三快照字段（`coupon_paid/coupon_issuer/coupon_share_rate`）暂不接入~~ **【已解除 2026-11-26】**：前置依赖（coupon 发行方字段、支付成功写快照、orders inner 查询接口）已完成，结算计算链路已接入，详见 6.2。

### 6.2 券分摊接入（2026-11-26）

前置链路（06 方案）：market 发券落 `issuer_type/issuer_id`、核销写 `used_amount`；orders `paySuccess` 调 market `/by-order` 取权威值，按 global/city 基线比例写入状态机快照（`OrderSnapshotDTO.couponPaid/couponIssuer/couponShareRate`）。

**trade 侧落地（本次）：**

- orders-manager 新增 inner 接口 `GET /inner/orders/coupon-share/{id}` 与 `/coupon-share/batch?ids=`，从 `biz_snapshot`（state=DISPATCHING，即支付事件写入行）反序列化返回三字段；归档历史单/无快照返回 null，由调用方兜底。
- `SettlementServiceImpl.buildItems`：订单收入明细之外，对**机构主体**（subjectType=3）且快照 `couponPaid>0` 的订单计算 `couponShare = round(paid×rate, DOWN)`；`capByCommission=true` 时取 `min(share, 本单commission)`；>0 则追加 `item_type=6` 负项（net=−share），并累计 `settlement.couponShare`；`platformSubsidy += paid − share`（个体主体 share=0，全额计入）。
- 汇总口径调整：`netAmount` 改为**明细净额求和**（含 item_type=6 负项），与红线复算天然一致；`gross` 不含分摊（红线 2）。
- 红线遵守：比例只来自快照，缺失按 0 并 error 告警（红线 5）；Feign 失败整批按无券处理并告警（漏算优于错算）；低于最低结算额的组不出单且不回写结算状态，下周期重扫天然完成负项结转（红线 4 的本期形态），`carry_forward` 列暂恒 0。
- 验证：`SettlementServiceImplCouponShareTest` 4 例通过（AC-S4-013 分摊金额、AC-S4-014 cap 封顶、个体主体不分摊、无券跳过）；orders-manager inner 接口直连复验 200 且三字段读取正确。

**遗留：** 分配阶段机构维度（`institution:{id}`）比例二次覆盖未实现（foundations `SysConfigApi.get` 不支持 objectId），当前快照记录的是支付时 global/city 基线比例；活动/机构维度覆盖随 foundations resolve 接口扩展后补（见 06 方案 §七）。

## 七、S4-B1 准入三表

```sql
CREATE TABLE provider_cert_material (
  id            BIGINT PRIMARY KEY,
  provider_id   BIGINT      NOT NULL,
  provider_type TINYINT     NOT NULL,
  cert_type     TINYINT     NOT NULL COMMENT '1身份证 2健康证 3无犯罪承诺 4技能证书 5培训合格',
  cert_no       VARCHAR(64) NULL,
  file_key      VARCHAR(512) NULL,
  valid_from    DATE        NULL,
  expire_at     DATE        NULL COMMENT 'NULL 表示长期有效',
  verify_status TINYINT     NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  verify_by     VARCHAR(64) NULL,
  verify_at     DATETIME    NULL,
  reject_reason VARCHAR(255) NULL,
  created_at    DATETIME    NOT NULL,
  updated_at    DATETIME    NOT NULL,
  KEY idx_provider_type (provider_id, cert_type),
  KEY idx_expire (expire_at, verify_status)
) COMMENT '准入材料';

CREATE TABLE cert_exam (
  id            BIGINT PRIMARY KEY,
  exam_type     TINYINT     NOT NULL COMMENT '1入驻培训 2服务意识 3服务项SOP',
  serve_type_id BIGINT      NULL COMMENT 'SOP 考试按服务类型',
  version       INT         NOT NULL DEFAULT 1,
  title         VARCHAR(64) NOT NULL,
  question_count INT        NOT NULL,
  pass_score    INT         NOT NULL DEFAULT 80,
  status        TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  created_at    DATETIME    NOT NULL,
  UNIQUE KEY uk_type_serve_ver (exam_type, serve_type_id, version)
) COMMENT '准入考试';

CREATE TABLE cert_exam_record (
  id          BIGINT PRIMARY KEY,
  provider_id BIGINT      NOT NULL,
  exam_id     BIGINT      NOT NULL,
  score       INT         NOT NULL,
  passed      TINYINT     NOT NULL DEFAULT 0,
  attempt_no  INT         NOT NULL DEFAULT 1,
  answers     JSON        NULL,
  created_at  DATETIME    NOT NULL,
  KEY idx_provider (provider_id, exam_id)
) COMMENT '考试记录';
```

考试通过后写 `provider_cert_material(cert_type=5, verify_status=1)`，**不要**另建一张"是否通过考试"的表——单一事实来源。

## 八、S4-B2 材料有效期与健康证到期（**最容易误封账号的地方**）

### 8.1 三态处理

| 状态 | 判定 | 动作 |
|---|---|---|
| 即将到期 | `expire_at` 距今 ≤ 30 天 | 站内信 + 服务者端红点，**不影响接单** |
| 已过期 | `expire_at < today` | **停止"可抢单"能力**，已接订单继续履约 |
| 材料驳回 | `verify_status=2` | 停止可抢单，提示补件原因 |

### 8.2 红线：不要用账号状态承载可接单能力

**禁止**把健康证过期写成 `provider.status = 停用` 或 `FoundationStatusEnum.DISABLE`。

理由：
- 账号状态是**身份级**的（封禁、禁用），一旦置为 DISABLE，服务者连登录、查看历史订单、提现都受影响，客服每天要解封；
- 材料过期是**能力级**的（暂时不能接新单），应落在独立字段。

**定死**：新增 `provider_seize_permission`（或在 `provider_pool` 增加 `can_seize` 字段）：

```sql
ALTER TABLE provider_pool
  ADD COLUMN can_seize TINYINT NOT NULL DEFAULT 1 COMMENT '0不可抢单（材料过期/停单/复审）',
  ADD COLUMN block_reason VARCHAR(128) NULL;
```

抢单入口统一读 `can_seize`，为 0 时返回 `607`/`608` 并给出具体原因文案（"健康证已过期，请上传新证后恢复接单"）。

### 8.3 在途单处理

已接单（`orders_serve.status in (1,2)`）不受影响，允许完成；完成后不再派新单。这条必须写进测试用例——**否则会出现"证过期当天，正在服务的单被判异常"**。

## 九、S4-B3 考试与三关准入

### 9.1 三关顺序（不可跳）

```
1 入驻培训（exam_type=1）→ 2 服务意识（exam_type=2）→ 3 服务项 SOP（exam_type=3，按 serve_type）
```

`cert_exam` 未配置时**允许跳过**（避免新城市无法开城），但要在准入状态里标记"未配置"，不得伪造通过。

### 9.2 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/worker/cert/exams` | 我可参加的考试与被拦截原因 |
| POST | `/worker/cert/exam/{id}/submit` | 交卷（返回分数与是否通过） |
| GET | `/worker/cert/status` | 准入状态总览（哪项缺、哪项过期、差什么） |
| POST | `/operation/cert/{providerId}/verify` | 人工审核材料 |
| GET | `/operation/cert/expiring` | 即将到期清单 |

### 9.3 考试规则

- 免费，不限次数，但同一考试 24 小时内最多 3 次（`cert.maxAttemptPerDay=3`，防刷题机）；
- 通过分数 `pass_score`（默认 80）；
- 交卷即算分并落 `cert_exam_record`，**不做人工阅卷**（客观题）；
- SOP 考试按 `serve_type` 隔离：没通过保洁 SOP，不影响家电清洗接单。

## 十、S4-B4 前 3 单新手抽检

- 判定：该服务者**已完成单 < `cert.newbieOrderCount`(3)** → 订单标记 `is_newbie_order=1`；
- 标记落在 `orders`（或 `biz_snapshot`），**不要**在抽检时实时算"这人做了几单"（并发下会算错）；
- 抽检 = 证据链 100% 人工审（复用 `16` 的 `serve_proof_photo.audit_status`）；
- 出现 1 次差评或 1 次抽检驳回 → 转人工复核，复核不过延长 3 单（记 `cert.newbie_extend_count`）。

## 十一、前端

| 页面 | 端 | 要点 |
|---|---|---|
| 结算单列表/详情 | 机构 | 逐单可展开；显示"原价小计/佣金/平台补贴/退款扣回/罚金/应结"六行，不能只给一个总数 |
| 确认/异议 | 机构 | 异议必须选具体条目，不能只填文字（否则运营无法定位） |
| 我的收入 | 服务者 | 按结算周期分组；显示"平台活动补贴另计，不影响你的收入" |
| 结算管理/付款清单 | 运营 | 导出含账户信息（脱敏）；回填凭证号；**未确认的单不可打款** |
| 证照与考试 | 服务者 | 每项材料的状态、到期日、驳回原因；"缺什么、还差几单"要明确 |

## 十二、验收

- `AC-S4-001` 10 笔订单（1 退款、1 罚金、1 平台券）生成结算单，`net` 与逐项复算一致，误差 0。
- `AC-S4-002` `settlement` 汇总 = `settlement_item` 分组求和，误差 0，否则拒绝出单。
- `AC-S4-003` 佣金率配成 `15`（百分数）被拦截；存 `0.15` 时 100 元订单佣金 15 元。
- `AC-S4-004` 平台券订单：服务者 `net` 不因券而减少（`platform_subsidy` 补齐差额）。
- `AC-S4-013` 同一张 20 元平台券、订单佣金 12 元，把某机构的分摊比例从 0 改为 30%：该机构结算单出现 `item_type=6` 负项 6 元，服务者 `net` 不变，平台补贴由 20 变 14。**未改代码、未发版。**
- `AC-S4-014` 把分摊比例改到 100% 且券 20 元、佣金 12 元：分摊被 `capByCommission` 截到 12 元，机构应结不因该单变负。关闭 `capByCommission` 后再验证机构应结为负时生成 `carry_forward`，且**当期不产生扣款流水**。
- `AC-S4-015` 支付时机构分摊 0%，结算前改成 30%：历史订单结算仍按快照 0% 分摊，**不得追溯扣款**。
- `AC-S4-005` 已归档结算单发生退款，不修改原单，下期生成 `item_type=2` 扣回。
- `AC-S4-006` 已确认结算单金额不可改，只能走异议流程。
- `AC-S4-007` 打款金额与 `net_amount` 差 0.01 被拒；同一凭证号重复使用被拒。
- `AC-S4-008` 健康证过期当天：新单抢单被拒（提示具体原因），**在途单仍可完成**。
- `AC-S4-009` 材料过期**不改变账号状态**，服务者仍可登录、查看历史、申请提现。
- `AC-S4-010` 未通过 SOP 考试的服务类型，该类型订单不出现在可抢列表。
- `AC-S4-011` 第 4 单起恢复正常抽检比例，前 3 单 100% 进队列。
- `AC-S4-012` 全部费率、周期、门槛来自配置中心，改后 5 秒生效。

## 十三、回滚

| 改动 | 开关/方式 |
|---|---|
| 结算功能 | `settle.enabled=false`，入口隐藏；已生成的结算单保留只读 |
| 佣金率新配置 | 保留旧读法分支一个版本，用 `commission.useNewSource=true/false` 切换 |
| 准入考试拦截 | `cert.requireExam=false` 一键放行（**仅限紧急开城，需运营书面审批**） |
| 材料到期停接单 | `cert.blockSeizeOnExpire=false` 关闭拦截，改为仅提醒 |

> 准入拦截是所有开关里**风险最高**的一个：关掉意味着过期证也能接单。所以它必须有审批留痕，且关闭后运营端首页显示一条红色横幅提示"当前已关闭证照拦截"。
