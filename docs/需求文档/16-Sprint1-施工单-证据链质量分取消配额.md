# 16 Sprint 1 施工单（证据链 · 质量分 · 取消配额）

> 版本：v1.0｜更新：2026-11-10｜状态：**施工中**｜配套：`15`（详规）、`13`（参数中心）
> **用途**：直接交给编码的大模型/开发者执行。每张任务卡自带 DDL、接口、实现步骤、禁止事项、自测用例。
> **前置依赖**：`13` 的 `ConfigService` 必须已可用（Sprint 1 第 8 项）。若未就绪，先用 `config-defaults.yml` + 常量占位并在代码标注 `// TODO: 接 ConfigService`，**但不得把数值写进业务逻辑**。
>
> **施工范围说明（2026-11-23 补）**：本单只覆盖证据链/质量分/取消配额三类卡；`12` Sprint 1 的 P0 修复（`GAP-PAY/MK/SEC/DISP/FD/ORD`）与参数中心（`GAP-CFG-001~005`）**不在本单**，需另出 Sprint 1-B 施工卡或并入本单（见 `12` 十二·4、`22` #D1）。本单头部所述 `ConfigService` 属 Sprint 1 第 8 项，非外部前置。

## 〇、本轮范围与不做

| 做 | 不做（下一轮） |
|---|---|
| `OD-PROOF-001` 履约证据链（打卡/照片/异常/完工/确认/报告） | 周期单 `OD-CYC-001` |
| `WK-QUAL-001` 质量分与处罚（规则/流水/申诉/停单） | 次卡 `MK-CARD-001` |
| `WK-QUOTA-001` 取消配额与免罚 | 分层池 `AG-POOL-001` |
| 三者所需的表、接口、页面、Job、配置 Key | 结算 `TR-SET-001` |

**总工作量估算**：后端 12 人日、前端 8 人日、测试 4 人日（含联调）。

> **SOP 依赖说明（2026-11-10 补）**：本单 `S1-A2` 的完工校验包含"必做 SOP 步骤全部勾选"，但 `serve_sop` 表排在 Sprint 2（见 `18`）。**本轮实现方式**：该服务项未配置 SOP 时**跳过此项校验**，不报错；`18` 的 `S2-B0` 建表后自动生效，本节代码无需改动。**禁止**为了跑通而在代码里写死一份步骤清单——那会立刻变成第二处硬编码规则。

## 一、任务卡总览

| 卡号 | 标题 | 依赖 | 产出 | 人日 |
|---|---|---|---|---|
| S1-A1 | 建表与分片配置 | 无 | 6 张表 + shardingsphere 配置 | 1 |
| S1-A2 | `ServeProofService`（打卡/照片/异常/完工/确认） | S1-A1、A4 | 8 个接口 | 4 |
| S1-A3 | 状态流转改造（打卡驱动开始服务） | S1-A2 | `OrdersServeManagerServiceImpl` 改造 | 2 |
| S1-A4 | 服务报告生成 | S1-A2 | 报告页 + 存储 | 2 |
| S1-B1 | `QualityService`（计分/流水/申诉/停单） | S1-A1 | 6 个接口 + 日算 Job | 4 |
| S1-B2 | 违规事件接入（打卡/完工/取消/评价） | S1-B1、A2 | 事件监听 | 2 |
| S1-C1 | `CancelQuotaService` | S1-A1 | 3 个接口 + 月重置 | 2 |
| S1-C2 | 取消入口改造（三端） | S1-C1 | 复用现有取消接口 | 2 |
| S1-F1 | 服务者端：打卡/拍照/异常/完工页 | A2 | uni-app 页面 | 4 |
| S1-F2 | 用户端：确认/报告页 | A2、A4 | uni-app 页面 | 2 |
| S1-F3 | 运营端：异常池/质量分/配额页 | B1、C1 | 后台页面 | 2 |

## 二、S1-A1 建表与分片配置

### 2.1 表清单与归属

| 表 | 库 | 分片键 | 说明 |
|---|---|---|---|
| `serve_proof` | `xinfei-orders-0/1/2` | `serve_provider_id % 3` | 与 `orders_serve` 同策略，保证本地 join |
| `serve_proof_photo` | 同上 | 随 `serve_proof`（`serve_id`） | 照片元数据 |
| `provider_quality` | `xinfei-foundations` | 不分片 | 服务者当前分 |
| `quality_event` | `xinfei-foundations` | 不分片 | 扣分流水 |
| `cancel_quota` | `xinfei-foundations` | 不分片 | 月度额度 |
| `serve_proof_report` | `xinfei-orders-*` | 随 `serve_proof` | 报告快照（可选，也可只存 OSS） |

### 2.2 DDL

```sql
-- 在 xinfei-orders-0/1/2 各执行一次（物理表名带分片后缀，见 shardingsphere 配置）
CREATE TABLE serve_proof (
  id                BIGINT PRIMARY KEY,
  serve_id          BIGINT       NOT NULL COMMENT '服务单id=订单id',
  order_id          BIGINT       NOT NULL,
  user_id           BIGINT       NOT NULL COMMENT '冗余，供C端按用户定位库',
  provider_id       BIGINT       NOT NULL,
  provider_type     TINYINT      NOT NULL COMMENT '2个体 3机构',
  checkin_time      DATETIME     NULL,
  checkin_lng       DECIMAL(10,6) NULL,
  checkin_lat       DECIMAL(10,6) NULL,
  checkin_distance_m INT         NULL COMMENT '打卡点距客户地址米数',
  checkin_type      TINYINT      NULL COMMENT '1定位 2核销码',
  finish_time       DATETIME     NULL,
  finish_lng        DECIMAL(10,6) NULL,
  finish_lat        DECIMAL(10,6) NULL,
  customer_confirm_type TINYINT  NULL COMMENT '1客户确认 2核销码 3超时自动',
  customer_confirm_time DATETIME NULL,
  status            TINYINT      NOT NULL DEFAULT 1 COMMENT '1已打卡 2服务中 3待确认 4已确认 5异常',
  report_url        VARCHAR(255) NULL,
  abnormal_flag     TINYINT      NOT NULL DEFAULT 0 COMMENT '1存在未处理异常',
  created_at        DATETIME     NOT NULL,
  updated_at        DATETIME     NOT NULL,
  KEY idx_order (order_id),
  KEY idx_user (user_id),
  KEY idx_provider (provider_id, status)
) COMMENT '履约证据主表';

CREATE TABLE serve_proof_photo (
  id          BIGINT PRIMARY KEY,
  proof_id    BIGINT      NOT NULL,
  serve_id    BIGINT      NOT NULL,
  provider_id BIGINT      NOT NULL,
  photo_type  TINYINT     NOT NULL COMMENT '1服务前 2服务中 3服务后 4异常',
  oss_key     VARCHAR(512) NOT NULL,
  angle_tag   VARCHAR(32) NULL COMMENT '全景/厨房/卫生间等',
  step_no     INT         NULL,
  audit_status TINYINT    NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  uploaded_at DATETIME    NOT NULL,
  KEY idx_proof (proof_id),
  KEY idx_serve_type (serve_id, photo_type)
) COMMENT '履约照片';

-- xinfei-foundations 执行
CREATE TABLE provider_quality (
  provider_id     BIGINT PRIMARY KEY,
  provider_type   TINYINT      NOT NULL,
  city_code       VARCHAR(32)  NOT NULL,
  score           DECIMAL(5,2) NOT NULL DEFAULT 100.00,
  base_score      DECIMAL(5,2) NOT NULL DEFAULT 100.00 COMMENT '近100条评价均分（百分制）',
  deduct_total    DECIMAL(6,2) NOT NULL DEFAULT 0.00,
  eval_count      INT          NOT NULL DEFAULT 0,
  status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 2停单 3复审 4封禁',
  stop_until      DATETIME     NULL,
  last_calc_at    DATETIME     NULL,
  updated_at      DATETIME     NOT NULL
) COMMENT '服务者质量分';

CREATE TABLE quality_event (
  id            BIGINT PRIMARY KEY,
  provider_id   BIGINT       NOT NULL,
  provider_type TINYINT      NOT NULL,
  city_code     VARCHAR(32)  NOT NULL,
  rule_code     VARCHAR(32)  NOT NULL COMMENT 'FAKE_CHECKIN/FAKE_FINISH/NO_SHOW/LATE/PRIVATE_DEAL/OVERCHARGE/INSULT/LEAK',
  score_delta   DECIMAL(5,2) NOT NULL,
  fine_amount   DECIMAL(10,2) NOT NULL DEFAULT 0,
  biz_id        BIGINT       NULL COMMENT '订单/服务单id',
  evidence      JSON         NULL,
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1待生效 2生效 3申诉中 4撤销',
  appeal_deadline DATETIME   NOT NULL,
  operator      VARCHAR(64)  NULL,
  reason        VARCHAR(512) NULL,
  created_at    DATETIME     NOT NULL,
  KEY idx_provider_time (provider_id, created_at)
) COMMENT '质量分流水';

CREATE TABLE cancel_quota (
  id                BIGINT PRIMARY KEY,
  subject_id        BIGINT      NOT NULL,
  subject_type      TINYINT     NOT NULL COMMENT '1个体 2机构 3客户',
  month             CHAR(7)     NOT NULL COMMENT 'YYYY-MM',
  free_total        INT         NOT NULL,
  free_used         INT         NOT NULL DEFAULT 0,
  late_cancel_count INT         NOT NULL DEFAULT 0,
  updated_at        DATETIME    NOT NULL,
  UNIQUE KEY uk_subject_month (subject_id, subject_type, month)
) COMMENT '取消额度';
```

### 2.3 分片配置（必改，否则插入失败）

`xfjz-orders-base/src/main/resources/shardingsphere-jdbc-dev.yml` 新增：

```yaml
serve_proof:
  actual-data-nodes: ds${0..2}.serve_proof_${0..66}
  database-strategy:
    standard:
      sharding-column: serve_provider_id
      sharding-algorithm-name: db-mod3
  table-strategy:
    standard:
      sharding-column: id
      sharding-algorithm-name: serve-table-15m
```

> **红线**：`serve_proof` 的分片键必须与 `orders_serve` 一致（`serve_provider_id`），否则服务端查询会全路由。C 端按 `user_id` 查报告时，用冗余 `user_id` 先定位库（`user_id % 3`），再按 `order_id` 查——**不要在 SQL 里跨库 join**。

### 2.4 自测

- 插入一条 `serve_provider_id=100` 的 proof，确认落在 `xinfei-orders-1`（100%3=1）。
- 用 `order_id` 查不到跨库数据时，检查是否走了 `user_id` 定位。

## 三、S1-A2 `ServeProofService`

### 3.1 接口

| 方法 | 路径 | 鉴权 | 入参 | 出参要点 |
|---|---|---|---|---|
| POST | `/worker/serve/{serveId}/checkin` | WORKER | `lng, lat, addressId?` | `checkin_distance_m, status` |
| POST | `/worker/serve/{serveId}/photo` | WORKER | multipart + `photoType, angleTag, stepNo?` | `photoId` |
| POST | `/worker/serve/{serveId}/exception` | WORKER | `type, desc, photoIds[]` | `ticketId` |
| POST | `/worker/serve/{serveId}/complete` | WORKER | `lng?, lat?` | `pass, failReasons[]` |
| POST | `/consumer/orders/{orderId}/confirm` | C_USER | — | `status` |
| POST | `/consumer/orders/{orderId}/verify-code` | C_USER | `code` | `status` |
| GET | `/consumer/orders/{orderId}/report` | C_USER | — | `reportUrl, photos, steps` |
| GET | `/operation/proof/abnormal` | OPERATION | 分页 | 异常列表 |

### 3.2 实现步骤（按顺序）

1. `ServeProofMapper` 按 `serveId` 查 proof；不存在则新建（幂等，`serve_id` 唯一）。
2. **打卡**：
   - 读 `proof.geofenceMeters`；
   - 用客户地址经纬度算球面距离（Haversine，米）；
   - 超距 → 抛业务异常"请到达服务地址后再打卡"，写一条 `quality_event`(FAKE_CHECKIN 候选，待运营确认) 与"远距尝试"日志；
   - 合规 → 写 `checkin_*`，状态 1→2，调用 `OrdersServeManagerService.startServe(serveId)` 触发 `start_serve` 事件（现有状态机不变）。
3. **照片**：先校验 `photo_type` 与数量上限（`proof.maxPhotosPerType=10`），再写 OSS，返回 key；写 `serve_proof_photo`。
4. **异常上报**：写 `serve_proof_photo(photo_type=4)` + 调 `05` 售后工单创建接口；`serve_proof.abnormal_flag=1`。
5. **完工校验**（核心，逐条返回原因）：
   ```
   if (!checkin) fail("请先到达服务地址打卡")
   if (afterPhotos < proof.minAfterPhotos) fail("服务后照片不足 N 张")
   if (sopRequiredStepsUnfinished) fail("必做步骤未完成：xxx")
   if (abnormal_flag == 1) fail("存在未处理异常，请先处理")
   ```
   全通过 → 状态 3（待确认），调用 `complete_serve`？**注意**：`06` 的状态机是 `300 → 500`，客户确认前不能进 500。因此 `complete` 只置 proof 状态 3，**订单仍停在 300**，客户确认后才触发 `complete_serve`。
6. **客户确认**：校验操作人 = 订单 `user_id`；置 proof 状态 4；触发 `complete_serve`（300→500）。
7. **超时自动确认**：XXL-Job 每分钟扫 `status=3 且 finish_time + autoConfirmHours < now()`，置 4，`confirm_type=3`，触发 `complete_serve`。

### 3.3 禁止事项

- 不得新增订单状态值（`06` 的状态机是契约）。
- 不得在 `complete` 时直接改订单到 500。
- 不得把距离阈值写死，必须读 `ConfigService`。
- 不得跳过归属校验（`GAP-SEC-001` 的前车之鉴）：每个接口先校验 `serveId` 与当前登录人的 provider 关系。

### 3.4 自测用例

| 用例 | 预期 |
|---|---|
| 距离 500m 打卡 | 400 + "请到达服务地址后再打卡" |
| 距离 280m 打卡 | 200，订单状态 200→300 |
| 无照片点完工 | 400 + 明确原因 |
| 2 张服务后照片点完工 | 400；补到 3 张后 200 |
| 未处理异常点完工 | 400 |
| 客户确认 | 订单 300→500 |
| 24h 未确认 | 自动确认，`confirm_type=3` |

## 四、S1-A3 状态流转改造

**改动点**：`xfjz-orders` 的 `OrdersServeManagerServiceImpl`。

1. 服务者端"开始服务"入口改为调用 `ServeProofService.checkin`（旧接口保留兼容 1 个版本，标记 `@Deprecated`）。
2. `completeServe` 入口增加 proof 校验；校验失败抛 `BusinessException` 并回传原因列表。
3. 服务单详情接口增加 `proofStatus/canCheckin/canComplete/failReasons` 字段，供前端置灰。

**回归风险**：`06` 的 `start_serve`、`complete_serve` 事件必须仍只触发一次（幂等键：`serveId + event`）。

## 五、S1-A4 服务报告

1. 客户确认后异步生成（MQ 或事务后事件），避免阻塞主链路。
2. 内容：服务项、SOP 步骤完成情况、服务前后照片、时长、服务者、备注、平台保障说明。
3. 存储：HTML 快照存 OSS，`report_url` 回写；同时落 `serve_proof_report`（可选）。
4. 报告页只读，不可被服务者修改；运营可在后台查看同一份。

## 六、S1-B1 `QualityService`

### 6.1 计分实现

```java
// 伪代码，数值全部来自配置
BigDecimal base = evalAvgLast100(providerId);      // 无评价 -> 100.00（百分制）
BigDecimal deduct = sumScoreDelta(providerId, windowDays=quality.deductWindowDays);
BigDecimal score = base.subtract(deduct);
```

- 评价均分：取最近 100 条**主动评价**（排除自动好评、排除同一周期单的重复加权）。
- 扣分累计窗口：`quality.deductWindowDays=90`（90 天前扣分不再计入，但停单/封禁记录不解除）。
- 每日 02:00 全量重算；违规事件发生时实时增量更新。

### 6.2 处置

| 条件 | 动作 |
|---|---|
| `score < 60` | `status=2`，`stop_until = now + 7d`，发通知 |
| `score < 40` | `status=3`，人工复审队列 |
| 严重违规累计 3 次 | `status=4`，封禁 + 黑名单 |
| `stop_until` 到期且分数 ≥60 | `status=1` 自动恢复 |

> 收敛：质量分统一为**百分制**（与 `21 P-03` 的准入 ≥85 / 停单 <60、`18 §9.1` 一致）；见 `23-需求文档审查报告.md` P0-14。

### 6.3 接口

`GET /worker/quality/my`、`POST /worker/quality/appeal`（`eventId + reason + evidence`）、`GET /operation/quality/list`、`POST /operation/quality/penalty`、`POST /operation/quality/appeal-review`、`GET /operation/quality/event/{id}`

### 6.4 申诉规则

- `appeal_deadline = created_at + quality.appealDays(7)`；
- 申诉期内 `status=1 待生效`，**不扣分、不扣罚**；
- 申诉成立 → `4 撤销`，分数与罚金回滚（写反向流水，不删原记录）；
- 逾期未申诉 → 自动 `2 生效`。

### 6.5 自测

| 用例 | 预期 |
|---|---|
| 虚假打卡事件 | 生成 `quality_event`，7 天内生效；分数不变（待生效） |
| 第 8 天未申诉 | 自动生效，分数 -2，罚金 = 2×50 |
| 申诉撤销 | 写反向流水，分数回滚 |
| 分数 59 | 停单 7 天，第 8 天恢复 |
| 120 条评价 | 仅取最近 100 条 |

## 七、S1-C1 `CancelQuotaService`

### 7.1 逻辑

```
month = now.format("yyyy-MM")
quota = getOrCreate(subjectId, subjectType, month)
isLate = (预约时间 - now) < quota.lateCancelMinutes
if (isLate) { 直接扣分; quota.late_cancel_count++ ; return; }
if (quota.free_used < quota.free_total) { quota.free_used++ ; 免罚 }
else { 扣分 + 降权 7 天 }
```

### 7.2 接口

`GET /worker/quota/my`、`GET /consumer/quota/my`、`POST /operation/quota/adjust`（人工补额度，必填原因）

### 7.3 月重置

XXL-Job 每月 1 日 00:05 预生成当月记录（或懒加载 `getOrCreate`，推荐懒加载 + 定时兜底）。

### 7.4 自测

| 用例 | 预期 |
|---|---|
| 第 1–3 次取消（提前 3 天） | 不扣分 |
| 第 4 次取消 | 扣 3 分，权重 -0.5 共 7 天 |
| 距预约 1 小时取消 | 扣分且 `late_cancel_count+1`，`free_used` 不变 |
| 次月 1 日 | 额度 3/0 |

## 八、S1-C2 取消入口改造

1. 服务者端 / 机构端 / 用户端取消入口统一调 `CancelQuotaService.checkAndConsume(...)`。
2. 返回体增加 `freeRemain`、`willDeductScore`、`willFine`，前端在确认弹窗里明确展示"这是你本月第 4 次取消，将扣 3 分"。
3. **文案红线**：不得写"免费取消"却不区分临期；不得隐藏扣分后果。

## 九、跨卡一致性检查

- `AC-S1-001` 打卡成功 → 订单 300；客户确认 → 500；中间状态不可跳。
- `AC-S1-002` 任何取消（三端）都会经过配额校验，无绕过入口（用 grep 检查所有 `cancel` 调用点）。
- `AC-S1-003` 质量分扣分与订单状态变化可双向追溯（`quality_event.biz_id` ↔ `serve_proof.serve_id`）。
- `AC-S1-004` 全部阈值来自配置；改配置 5 秒内生效（联调 `13` 验收 `AC-CFG-001`）。
- `AC-S1-005` 越权用例：用他人 `serveId` 调打卡/完工/确认 → 403。

## 十、给编码者的五条提醒

1. **先跑通"打卡→完工→确认"的窄链路**，再补照片审核、报告、异常工单等分支；不要一次性全铺。
2. `serve_proof` 是分片表，**每个 DAO 方法都要能说清走哪个分片键**，否则上线后全路由拖垮库。
3. 质量分是"可回滚"的：所有扣分都写流水，任何调整都写反向流水，**禁止 update 原记录**。
4. 取消配额是"可解释"的：前端必须显示剩余免罚次数，否则用户投诉"凭什么扣我分"。
5. 不要给 `orders` 表加新索引除非有 explain 证据；本轮所有新查询都应命中 `serve_proof` 自己的索引。

## 十一、Sprint 1-B：主链路 P0 修复施工卡（补充）

> 来源：`12` 八·Sprint 1 第 1–8 项。本单前八节只覆盖证据链/质量分/取消配额，以下 8 张卡补齐主链路 P0 修复，与本单同属 Sprint 1、同批交付。

| 卡号 | 修复项 | 改动点 | 验收（引用） | 主要风险 |
|---|---|---|---|---|
| `S1-D1` | 派单 Lua 恒真（`GAP-DISP-006`） | 重写 `orders-seize` 派单 Lua，`ordersNum` 判定改为真实计数 | `06 OD-DISP-004` 的 AC；机器派单返回非 -3 | 派单候选顺序、性能 |
| `S1-D2` | 券核销/领券/活动校验（`GAP-MK-001~004`） | 恢复 `OrdersCreateServiceImpl` 的 `couponApi.use`；补 `consumer/coupon` 领券与活动校验 | `08 MK-CPN-001~004` 的 AC（含并发只成功 1 次） | 跨库一致性、补偿回退 |
| `S1-D3` | 支付假成功/JSAPI/商户号（`GAP-PAY-001/002/004`） | 以渠道回调为准置状态；补 JSAPI 或明确"扫码兜底"；配置商户号 | `07` 支付 AC；`05 CU-PAY-001` | 回调幂等、金额校验 |
| `S1-D4` | 越权（`GAP-SEC-001`） | 所有按 id 的接口补归属校验（订单/服务/地址/券） | `AC-S1-005` 同款：他人 id → 403 | 漏改接口 |
| `S1-D5` | 派单半径/排除/转人工（`GAP-DISP-002/003/004`） | 半径读参数；维护已派名单；失败 3 次转异常池 | `06` 派单 AC | 与 `S1-D1` 同文件，防冲突 |
| `S1-D6` | 0 元上架/单位统一（`GAP-FD-001/003`） | 改价/上架校验 `price>0`；服务单位统一 | `09 FD-SRV-001` 相关 AC | 历史数据单位 |
| `S1-D7` | 评价链路（`GAP-ORD-001`，决策 1） | 删 400 引用，统一 500 + 完成后 15 日窗口 | `06 GAP-ORD-001` 收敛、`05 CU-EVL` | 前端入口 |
| `S1-D8` | 参数中心（`GAP-CFG-001~005` + `GAP-DISP-001` 快照） | 配置表 + `ConfigService` + 后台界面 + 参数迁出 + 支付时快照 | `13 AC-CFG-001~005` | 迁移面广（119 key） |

**交付顺序**：`S1-D8`（参数中心）先行，其余卡读参数依赖它；`S1-D1`/`S1-D5` 同文件需一次改完。
**与 `22` 的关系**：D1 关闭依据即本节；D4（契约落盘）不在本 Sprint。
