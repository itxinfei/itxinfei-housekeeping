# 18 Sprint 2 施工单（周期单 · 分层供给池 · SOP 最小可用）

> 版本：v1.0｜更新：2026-11-10｜状态：**未实施**｜配套：`15`（详规）、`16`（Sprint 1 施工单）、`17`（合规）
> **用途**：可直接交给编码代理执行。每张卡自带 DDL、配置、接口、实现步骤、禁止事项、自测用例。

## 〇、范围、前置与两个必须先定死的口径

### 0.1 本轮范围

| 做 | 不做（Sprint 3/4） |
|---|---|
| `OD-CYC-001` 周期服务订单（合约 + 子单生成 + 改期 + 终止） | 次卡 `MK-CARD-001` |
| `AG-POOL-001` 分层供给池（三池 + 派单顺序 + 周度重算） | 结算 `TR-SET-001` |
| `FD-SOP-001` **最小可用版**（建表 + 下单快照 + 步骤提交 + 完工校验） | 准入考试 `WK-CERT-002` |
| 周期单与池相关的配置 Key 全部进参数中心 | 自动扣款（签约代扣） |

**工作量**：后端 14 人日、前端 7 人日、测试 5 人日。

### 0.2 为什么 SOP 要提前到本轮

Sprint 1 的 `OD-PROOF-001` 完工校验要求"必做 SOP 步骤全部勾选"（`16` 三·3.2 第 5 步）。但 `serve_sop` 表原计划在 Sprint 2 才建，**这会让 Sprint 1 的完工校验无法实现**。

处理方式（二选一，已在 `16` 补了备注）：
- **推荐**：Sprint 1 期间 SOP 校验降级为"若该服务项未配置 SOP，则跳过此项校验"；Sprint 2 建表后自动生效，代码不改。
- 不推荐：Sprint 1 先写死一份步骤清单（会立刻变成第二个"硬编码规则"）。

因此本轮把 SOP 的**最小可用部分**（建表、下单快照、步骤勾选、完工校验接入）作为首卡，管理端的 SOP 编辑器与审批留到 Sprint 3。

### 0.3 口径一：周期单到底谁收钱（**必须先定，否则合规与账务全错**）

这是本轮最容易被做错的地方。三种方案：

| 方案 | 收钱方式 | 问题 | 结论 |
|---|---|---|---|
| ❌ 父单一次收全款 | 下单时付 N 期总额 | 平台预收未来 3～23 期服务款，**实质构成预付资金**，与 `17` 的结论直接冲突；服务周期还可能超过地方 6 个月上限 | 不用 |
| ✅ 父单只做合约容器，按期收 | 首期子单单独支付，后续每期生成后各自支付 | 体验略差（每期要付一次），可后接自动扣款缓解 | **采用** |
| 父单收首期 + 押金 | 收首期+1 期押金 | 押金也属预收，需单独合规评估 | 不用 |

**定死**：
- 父单（`biz_type=2`）**不产生交易单、不参与支付**，只是合约与进度容器，`pay_status` 恒为 0。
- 首期由子单（`biz_type=3`, `cycle_index=1`）承载，用户支付的是这张子单。
- 后续每期子单生成后有 `order.cycle.payWindowHours`（默认 24）支付窗口，超时该期自动取消并通知，**不影响后续期**。
- C 端文案统一为"按期付费"，不得出现"已购 N 次"这类预付表述（`17` 红线）。

### 0.4 口径二：分层池只影响"派给谁"，不动状态机

池级别是**派单过滤与排序条件**，不是订单状态。禁止把"观察池"、"优选池"设计成订单状态或服务者账号状态（会撞 `FoundationStatusEnum`）。池级别只存 `provider_pool.pool_level`，由派单查询读取。

## 一、任务卡总览

| 卡号 | 标题 | 依赖 | 产出 | 人日 |
|---|---|---|---|---|
| S2-A0 | `orders` 加 3 字段（分片表批量 ALTER） | 无 | 201+ 张物理表字段 | 1 |
| S2-A1 | 建 `order_cycle_plan` / `provider_pool` / `serve_sop` / `serve_sop_step` | A0 | 4 张表 + 配置 | 1 |
| S2-B0 | `SopService`（查询/步骤提交/完工校验接入） | A1 | 3 个接口 + 改造点 | 3 |
| S2-C1 | 创建周期单（C 端） | A1、B0 | 1 个接口 + 校验链 | 3 |
| S2-C2 | 子单生成 Job | C1 | 1 个 Job + 幂等 | 3 |
| S2-C3 | 改期 / 终止 / 折算退款 | C2 | 2 个接口 + 退款衔接 | 3 |
| S2-C4 | 运营视图与异常告警 | C2 | 2 个接口 | 1 |
| S2-D1 | `PoolService`（三池计算与人工调池） | A1、Sprint1-B1 | 2 个接口 + 周度 Job | 3 |
| S2-D2 | **派单顺序改造**（06 算法接入池级别） | D1 | Lua/ES/Service 改造 | 4 |
| S2-F1 | C 端：周期单下单/进度/改期/终止 | C1~C3 | 4 个页面 | 3 |
| S2-F2 | 服务者端：我的权益与池级别 | D1 | 1 个页面 | 1 |
| S2-F3 | 运营端：池管理 / 周期单列表 | D1、C4 | 2 个页面 | 3 |

## 二、S2-A0 `orders` 加字段（分片表批量 ALTER，**最容易翻车的一卡**）

### 2.1 为什么单独成卡

`orders` 是按 `user_id % 3` 分库、按 `floor((id % 10^10)/15,000,000)` 分表的**分片表**。ShardingSphere 的 DDL **不会自动广播到所有物理表**，只在当前连接命中的那张上生效。直接跑一条 ALTER，结果是"一部分物理表有新字段、一部分没有"，之后查询随机报 `Unknown column`，且极难定位。

### 2.2 正确做法

1. 从 `shardingsphere-jdbc-dev.yml` 读出 `orders` 的 `actual-data-nodes`（形如 `ds${0..2}.orders_${0..N}`），**以配置为准生成表清单，不要手写表号范围**。
2. 对 3 个库 × N+1 张物理表逐条执行 ALTER，一条失败即中断并打印表名。
3. 全部完成后，用 `information_schema.columns` 抽查校验：字段数必须等于 `3 × 物理表总数`。
4. 任何一张失败 → 停止后续 DDL，先修，不要"先跳过以后补"。

```powershell
# 只读配置得到物理表清单，再逐表 ALTER；数量以配置为准
$tables = 0..($N) | ForEach-Object { "orders_$_" }   # N 从 actual-data-nodes 读取
foreach ($db in @('xinfei-orders-0','xinfei-orders-1','xinfei-orders-2')) {
  foreach ($t in $tables) {
    mysql -h 192.168.20.130 -u xfjz -p123456 $db -e @"
ALTER TABLE $t
  ADD COLUMN biz_type        TINYINT NOT NULL DEFAULT 1 COMMENT '1单次 2周期父单 3周期子单',
  ADD COLUMN parent_order_id BIGINT  NOT NULL DEFAULT 0 COMMENT '子单指向父单id',
  ADD COLUMN cycle_index     INT     NOT NULL DEFAULT 0 COMMENT '第几期，从1开始',
  ADD INDEX idx_parent (parent_order_id);
"@
    if ($LASTEXITCODE -ne 0) { "FAILED: $db.$t"; exit 1 }
  }
}
```

### 2.3 索引提醒

`idx_parent` 每张物理表都加，会占空间但查询必须靠它（"某合约下所有子单"）。**不要**在 `orders` 上加其他新索引，除非有 explain 证据。

### 2.4 自测

- 任取一张表 `SHOW COLUMNS FROM orders_37 LIKE 'biz_type'` 有结果。
- 全表扫描校验：`SELECT COUNT(*) FROM information_schema.columns WHERE table_schema IN (...) AND column_name='biz_type'` 等于物理表总数。

## 三、S2-A1 建表

### 3.1 `order_cycle_plan`（广播表，3 库各一张）

```sql
CREATE TABLE order_cycle_plan (
  id                  BIGINT PRIMARY KEY,
  parent_order_id     BIGINT      NOT NULL,
  user_id             BIGINT      NOT NULL,
  city_code           VARCHAR(32) NOT NULL,
  serve_id            BIGINT      NOT NULL COMMENT '区域服务id',
  frequency           VARCHAR(16) NOT NULL COMMENT 'WEEKLY/BIWEEKLY/MONTHLY',
  periods             INT         NOT NULL,
  generated_periods   INT         NOT NULL DEFAULT 0,
  first_serve_time    DATETIME    NOT NULL,
  next_generate_time  DATETIME    NULL,
  reschedule_used     INT         NOT NULL DEFAULT 0,
  status              TINYINT     NOT NULL DEFAULT 1 COMMENT '1生效 2已结束 3已终止',
  fail_periods        INT         NOT NULL DEFAULT 0 COMMENT '连续失败期数',
  created_at          DATETIME    NOT NULL,
  updated_at          DATETIME    NOT NULL,
  UNIQUE KEY uk_parent (parent_order_id),
  KEY idx_next (status, next_generate_time)
) COMMENT '周期服务计划';
```

### 3.2 `provider_pool`（`xinfei-foundations`，不分片）

```sql
CREATE TABLE provider_pool (
  id            BIGINT PRIMARY KEY,
  provider_id   BIGINT      NOT NULL,
  provider_type TINYINT     NOT NULL COMMENT '2个体 3机构',
  city_code     VARCHAR(32) NOT NULL,
  pool_level    TINYINT     NOT NULL DEFAULT 2 COMMENT '1优选 2普通 3观察',
  quality_score DECIMAL(4,2) NOT NULL DEFAULT 5.00,
  orders_30d    INT         NOT NULL DEFAULT 0,
  entry_time    DATETIME    NULL,
  exit_time     DATETIME    NULL,
  exit_reason   VARCHAR(128) NULL,
  weight_offset DECIMAL(4,2) NOT NULL DEFAULT 0 COMMENT '降权为负值',
  penalty_until DATETIME    NULL COMMENT '降权失效时间',
  operator      VARCHAR(64) NULL,
  updated_at    DATETIME    NOT NULL,
  UNIQUE KEY uk_provider (provider_id, provider_type)
) COMMENT '服务者分层池';
```

### 3.3 `serve_sop` / `serve_sop_step`（`xinfei-foundations`）

```sql
CREATE TABLE serve_sop (
  id                BIGINT PRIMARY KEY,
  serve_item_id     BIGINT      NOT NULL,
  version           INT         NOT NULL DEFAULT 1,
  name              VARCHAR(64) NOT NULL,
  estimated_minutes INT         NOT NULL DEFAULT 60,
  tool_list         JSON        NULL,
  status            TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  effective_at      DATETIME    NULL,
  created_by        VARCHAR(64) NULL,
  created_at        DATETIME    NOT NULL,
  UNIQUE KEY uk_item_version (serve_item_id, version),
  KEY idx_item_status (serve_item_id, status)
) COMMENT '服务项SOP版本';

CREATE TABLE serve_sop_step (
  id               BIGINT PRIMARY KEY,
  sop_id           BIGINT       NOT NULL,
  step_no          INT          NOT NULL,
  title            VARCHAR(64)  NOT NULL,
  instruction      VARCHAR(512) NULL,
  required         TINYINT      NOT NULL DEFAULT 1,
  photo_required   TINYINT      NOT NULL DEFAULT 0,
  photo_min_count  INT          NOT NULL DEFAULT 1,
  duration_minutes INT          NOT NULL DEFAULT 5,
  UNIQUE KEY uk_sop_step (sop_id, step_no)
) COMMENT 'SOP步骤';
```

### 3.4 配置 Key（全部进 `13` 参数中心）

```
order.cycle.minPeriods=4 / maxPeriods=24 / aheadGenerateHours=24
order.cycle.payWindowHours=24 / rescheduleLimit=1 / rescheduleMinHours=24
order.cycle.maxFailPeriods=2
pool.preferredScoreMin=85 / preferredOrdersMin=20 / observeScoreMax=60
pool.recalcWeekday=1 / recalcHour=3
pool.preferSeizeAdvanceSeconds=30
pool.demotePenaltyWeight=-0.5 / penaltyDays=7
sop.requireStepCheck=true / sop.requireApproval=false（本轮不做审批）
```

### 3.5 一个必须做的约束

`serve_item` 同时只能有一个 `status=1` 的 SOP 版本。保存/发布时做校验，**不要靠唯一索引**（唯一索引是 `(serve_item_id, version)`，管不住 status）。

## 四、S2-B0 `SopService`（最小可用）

### 4.1 接口

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/worker/serve/{serveId}/sop` | WORKER | 返回该单快照版本的步骤与完成状态 |
| POST | `/worker/serve/{serveId}/sop/step` | WORKER | 勾选/取消勾选某步（`stepNo, done, photoIds[]`） |
| GET | `/operation/sop?serveItemId=x` | OPERATION | 查看版本列表（只读，编辑留 Sprint 3） |

### 4.2 下单快照

在订单创建时（`CU-ORD` 下单链路）把当前启用的 `sop_id + version` 写入订单快照 `biz_snapshot`（与区域参数同一时机，见 `13`）。**不要**在履约时实时查最新 SOP——否则运营中途改 SOP 会把在途订单的验收标准改掉。

### 4.3 完工校验接入

`ServeProofService.complete()` 增加一段：

```
List<SopStep> required = sopSnapshot(serveId).steps.filter(required)
List<Long> done = sopStepRecord(serveId)
missing = required - done
if (missing.notEmpty()) fail("必做步骤未完成：" + missing.map(title).join("、"))
```

**降级规则**：该服务项无 SOP 记录 → 直接跳过（不阻塞完工），并在报告页标注"该服务暂无标准作业流程"。

### 4.4 自测

| 用例 | 预期 |
|---|---|
| 服务项配 5 步（3 必做），勾 2 步点完工 | 拒绝，列出缺的 1 步标题 |
| 全勾选点完工 | 通过 |
| 服务项未配 SOP | 直接通过，不报错 |
| 运营把 SOP 改到 v2，在途单看步骤 | 仍是 v1（快照生效） |
| 同一服务项保存第 2 个启用版本 | 被拒，提示"请先停用 v1" |

## 五、S2-C1 创建周期单

### 5.1 接口

`POST /consumer/orders/cycle`
入参：`serveId, addressId, frequency(WEEKLY|BIWEEKLY|MONTHLY), periods, firstServeTime, couponId?, cardId?`
出参：`parentOrderId, firstSubOrderId, totalAmount, payAmount, periodAmount`

### 5.2 校验链（顺序不可乱）

1. 登录态 + 城市已开通 + `serve.sale_status=2`；
2. `periods` 在 `[minPeriods, maxPeriods]` 且是 `frequency` 的合法组合（如 WEEKLY 的 `periods` 不能超过 24）；
3. `firstServeTime >= now + 2h`；
4. 服务周期合规：`periods × frequency 天数 <= 180`（对应地方"服务周期 ≤6 个月"），超限提示"周期服务最长 6 个月"；
5. 地址在服务范围内（复用现有校验）；
6. 金额：`periodAmount` 取当前快照价，`totalAmount = periodAmount × periods`（**仅展示，不作为收款额**）；
7. 幂等：同一 `userId + serveId + firstServeTime` 10 分钟内重复提交返回原单（防重复点击）。

### 5.3 落库

- 建父单：`biz_type=2`、`parent_order_id=0`、`cycle_index=0`、`status=0 待支付`？**注意**：父单不支付，`status` 用 100 派单中会误导。建议父单 `status=500`（已完成）不合适。
  
  **定死**：父单 `status` 固定为 `100`（派单中）在语义上不符；改用 **`orders.status = 0` 且 `pay_status = 0`，并在 `biz_type=2` 上约定"父单状态不参与流转"**。父单只在 `order_cycle_plan` 与 C 端展示中使用。
  
  > **已定：落 `orders`、父单状态不流转**（`status=0` 不参与 `06 §七` 超时扫描，已加 `biz_type != 2` 豁免）。不得再采用"不落 orders"方案。
  >
  > 收敛：见 `22-矛盾对照表.md` #D5。`06 §七` 的 `cancelOverTimePayOrder` 已加 `biz_type != 2` 豁免，父单不会被超时任务误置 600；子单关闭用 `close_no_pay`（本单内部动作，不入 `06` 状态机事件集）。
- 建首期子单：`biz_type=3`、`parent_order_id=父单id`、`cycle_index=1`、`status=0`、`pay_status=0`，价格快照完整继承。
- 写 `order_cycle_plan`：`generated_periods=1`、`next_generate_time = 首期时间 + 频次天数 - aheadGenerateHours`。

### 5.4 自测

| 用例 | 预期 |
|---|---|
| `periods=2` | 拒绝，提示最少 4 期 |
| WEEKLY × 30 期 | 拒绝，提示周期上限 6 个月 |
| 正常 WEEKLY × 8 期 | 建 1 父 + 1 子，plan 正确 |
| 同一参数 10 分钟内重复提交 | 返回同一 `parentOrderId`，不新增 |
| 服务已下架 | 拒绝 |
| 父单 | 无交易单，`pay_status=0` |

## 六、S2-C2 子单生成 Job

### 6.1 Job 逻辑

```
每分钟：
  查 order_cycle_plan where status=1 and next_generate_time <= now()
  对每条：
    if (generated_periods >= periods) { status=2; continue; }
    if (存在未支付的上一期子单) { 将该期 close_no_pay → 600，推进 next_generate_time 后继续（不跳过本期） }
    if (serve 已下架) { 通知用户改约或换服务；不生成；fail_periods++ ; continue; }
    if (用户有进行中的退款单) { 跳过 }
    生成子单 cycle_index = generated_periods + 1
    继承：地址、服务项、价格快照、区域参数快照、sop_version
    generated_periods++
    next_generate_time = 本期预约时间 + 频次天数 - aheadGenerateHours
    if (generated_periods == periods) { 不再排下一期，等最后一期完成后 status=2 }
```

### 6.2 幂等（必须有）

- 唯一键：`(parent_order_id, cycle_index)` 唯一索引（在 `orders` 分片表上加不了全局唯一，因此**用 Redis 锁 + 生成前二次校验**：`SETNX cycle:{parentOrderId}:{index}`，TTL 10 分钟）。
- Job 重复执行或并发执行（多实例）时，第 2 个实例被锁挡掉。

### 6.3 支付窗口

子单生成后 `payWindowHours=24` 内未支付 → 该期取消（`cancel` 事件 → 600），发通知"本期未支付已取消，可联系客服补约"。**不影响后续期**，`next_generate_time` 照常推进。

### 6.4 支付后

子单支付成功 → 走正常 `payed` 事件（0→100 派单中）→ 派单。**优先派给上一期服务者**：拼装 ES 查询时，若 `dispatch.cycle.preferSameProvider=true` 且上期服务者仍在池内且档期未冲突，则定向派 1 轮（复用 `AG-POOL-001` 的定向派通道）。

### 6.5 自测

| 用例 | 预期 |
|---|---|
| 4 期周单，时间推进 | 按期生成，`cycle_index` 1→4 连续 |
| 最后一期生成后 | `next_generate_time` 为空，不再生成 |
| Job 连跑 3 次 | 只生成 1 张子单（锁 + 幂等） |
| 上期未支付 | 本期不生成，避免叠单 |
| 子单 24h 未支付 | 该期取消，后续期仍生成 |
| 上期服务者档期冲突 | 回落到正常派单，不报错 |

## 七、S2-C3 改期 / 终止 / 折算退款

### 7.1 改期

`POST /consumer/orders/cycle/{parentOrderId}/reschedule`
入参 `cycleIndex, newServeTime`。

校验：`cycleIndex` 对应子单状态 ∈ {0 待支付, 200 待服务}（已派单未服务的，需先征得服务者同意，否则拒绝并提示"已安排服务人员，请先联系取消"）；距原预约 `>= rescheduleMinHours(24)`；`reschedule_used < rescheduleLimit(1)`。

结果：改子单 `estimated_serve_time`，重算 `next_generate_time`，`reschedule_used++`。**不重算价格**（价格已快照）。

### 7.2 终止

`POST /consumer/orders/cycle/{parentOrderId}/terminate`
只允许在"无进行中服务"时终止（存在 300 服务中的期，先拒绝）。

计算：
```
未履约期数 = periods - 已支付且未服务的期数 - 已履约期数
可退金额 = Σ(各未履约子单实付金额)   // 按子单实付，不按总价折算
```
> **纠正一个常见错误**：不要用"总价 × 未履约期数 / 总期数"折算，因为各期可能有券、有卡抵扣、有调价，**按子单实付逐笔退才是账实一致**。

结果：未生成的期不再生成（`status=3`），已生成未支付的期直接关闭（`close_no_pay` → 600），已支付的期走 `TR-REF` 退款。

## 八、S2-C4 运营视图

`GET /operation/orders/cycle`（分页，支持 `status / city / userId / 异常` 筛选）
`GET /operation/orders/cycle/{parentOrderId}`（详情：期数进度、每期状态、失败原因）

异常告警规则：`fail_periods >= maxFailPeriods(2)` → 站内信 + 运营待办列表；`status=1` 但 `next_generate_time` 已过 2 小时未推进 → 告警（Job 卡死）。

## 九、S2-D1 `PoolService`

### 9.1 三池计算

```
quality = provider_quality.score（Sprint 1 产出）
orders30d = 近 30 天已完成单量

if (quality >= pool.preferredScoreMin && orders30d >= pool.preferredOrdersMin) -> PREFERRED
else if (quality < pool.observeScoreMax || 新入驻未过试单) -> OBSERVE
else -> NORMAL
```

**出池抑制**：已入优选池的，连续 2 周不达标才降级（`consecutiveFailWeeks` 记在 `provider_pool` 扩展字段或用 `updated_at` + 重算记录判定）。新入驻未过试单的判定复用 `WK-CERT-002` 的试单标记；Sprint 4 前可用"完成单 < 3"代替。

### 9.2 降权（与 `WK-QUOTA-001` 联动）

取消配额超额时：`weight_offset=-0.5`、`penalty_until=now+7d`。到期由周度 Job 或读取时惰性清除（**推荐读取时判断 `penalty_until < now` 则视为 0**，避免又加一个 Job）。

### 9.3 接口

`GET /worker/pool/my`（当前池级别、权益说明、距下一级的差距——**必须给"还差几单/几分"**，否则服务者无法改进）
`POST /operation/pool/adjust`（人工调池，必填 `reason`，写 `exit_reason` 与 `operator`）

### 9.4 周度重算 Job

每周 `recalcWeekday` 的 `recalcHour` 点执行：全量重算 → 与旧值比对 → 变更的发站内信（"你已进入优选池，本周可优先接单 30 秒"）→ 记变更日志。

## 十、S2-D2 派单顺序改造（本 Sprint 风险最高的一卡）

### 10.1 改造后的顺序

```
第 1 轮：优选池定向派（每轮 dispatch.perRoundCount 人，间隔 dispatch.roundIntervalSeconds）
   └ 无人接 → 第 2 轮：普通池抢单（seize.timeoutMinutes 内可抢）
        └ 超时 → 第 3 轮：观察池（仅低风险单）+ 扩大半径
             └ 连续 maxFailTimes → 转人工（异常订单池）
```

### 10.2 落地方式（三处改动）

**改动 1：ES 查询加池级别条件**
- `serve_provider_sync` / 服务者 ES 索引增加 `pool_level` 字段（需同步链路补这个字段，Canal 或双写）；
- 定向派轮只查 `pool_level=1`；抢单池查 `pool_level in (1,2)`；扩半径轮放开所有。

**改动 2：抢单可见时间差（优选池提前 30 秒）**
- 现状：支付成功 → `ORDERS_RESOURCE_STOCK` 库存立即置 1，所有人可抢。
- 改法：库存仍置 1，但在**抢单接口入口**校验 `seizeVisibleTime`：
  - 优选池：`pay_time + 0`
  - 普通池：`pay_time + pool.preferSeizeAdvanceSeconds(30)`
  - 观察池：`pay_time + 2×advance`
- 用 Redis `ORDERS_RESOURCE_STOCK` 的 field 扩展不可行（现有结构是 `field=订单id, value=可接人数`，不要改），**新增一个 Hash `ORDERS_SEIZE_VISIBLE:{cityIndex}`，field=订单id，value=普通池可见时间戳**。抢单时比对，早到返回"暂未开放给你，请稍后再试"（文案要给时间，不要只说失败）。

**改动 3：`dispatchOrdersScript.lua` 的 bug 修复（`06 OD-DISP-004` 已给）**
逐个确认：修复前后各跑一次单测，确认机器派单不再恒返回 `-3`。

### 10.3 与现有算法的兼容

- 现有"每轮取策略排序后第 1 人"保留，只是在候选集上先按 `pool_level` 过滤；
- `dispatch_strategy`（1/2/3）保留，池级别是**在策略之前的前置过滤**，不替代策略；
- 每轮人数、间隔从 `ConfigService` 读（`dispatch.perRoundNum / roundIntervalSeconds`），**不要用 `config_region` 的老字段**：该字段单位已冻结为"秒"（`09` 2.3），但与 `13` 的新 Key 语义重复，以 `ConfigService` 为唯一读取入口（`GAP-FD-003`）。

### 10.4 自测（必须真机验证，不能只单测）

| 用例 | 预期 |
|---|---|
| 优选池 A、普通池 B 同时在线，派 1 单 | A 收到定向派，B 收不到 |
| A 拒绝/超时后 | 回落到普通池，B 可抢 |
| 普通池 B 在支付后 10 秒抢 | 被拒，提示"30 秒后开放" |
| 支付后 35 秒普通池抢 | 成功 |
| 观察池服务者接普通单 | 收不到；接低风险单可收到 |
| 无人接单连续 3 轮 | 进异常订单池，运营可见 |
| Lua 修复后 | 机器派单返回订单 id，不再恒 -3 |

## 十一、前端

| 页面 | 端 | 要点 |
|---|---|---|
| 周期服务下单页 | C 端 | 频次选择 + 期数 + 首期时间；**明确展示"按期支付，本期 ${periodAmount}"**，不得显示"总价 ${totalAmount} 已支付" |
| 我的周期单 | C 端 | 进度条（已履约/进行中/待生成）、每期状态、剩余期数 |
| 改期弹层 | C 端 | 显示"本期还可改期 N 次"；超限按钮置灰并说明原因 |
| 终止确认 | C 端 | 逐期列出可退金额与合计（按子单实付），不写"按比例退款" |
| 我的权益 | 服务者端 | 当前池级别、本周权益、距下一级差多少单/多少分 |
| 池管理 / 周期单列表 | 运营端 | 调池必填原因；周期异常单独一列 |

## 十二、跨卡验收

- `AC-S2-001` 周期单父单不产生交易单，`pay_status=0`，任何支付回调不会把它置为已支付。
- `AC-S2-002` 4 期周单跑满：4 张子单、`cycle_index` 连续无缺号、全部结束后 `status=2`。
- `AC-S2-003` Job 并发两实例只生成一张子单。
- `AC-S2-004` 终止退款按子单实付逐笔，与 `trading` 记录逐笔核对，误差 0。
- `AC-S2-005` 服务项无 SOP 时完工不受阻；有 SOP 时缺步骤被拒。
- `AC-S2-006` 优选池/正常/观察三档派单顺序符合 `15` 七·7.2。
- `AC-S2-007` 抢单时间差生效，文案给出剩余秒数。
- `AC-S2-008` 池级别变更不发订单状态、不改账号状态，只影响派单查询。
- `AC-S2-009` 全部阈值来自配置中心，改后 5 秒生效（联调 `13` `AC-CFG-001`）。

## 十三、回滚方案

| 改动 | 回滚方式 |
|---|---|
| `orders` 加字段 | 字段只增不改语义，保留即可；回滚代码后旧逻辑忽略新字段，**不要回滚 DDL**（分片表回滚风险高于收益） |
| 周期单功能 | 关闭 `order.cycle.enabled=false`，入口隐藏；已建周期单继续生成（给运营手动终止） |
| 派单顺序 | `pool.enabled=false` 一键回落到原算法（原算法代码保留一个版本） |
| 抢单时间差 | `pool.preferSeizeAdvanceSeconds=0` 即关闭 |
| SOP 校验 | `sop.requireStepCheck=false` 即跳过 |

> 每个开关都必须真实存在且被代码读取，**不能写在文档里而代码没实现**——这是回滚方案本身的最大失效点。
