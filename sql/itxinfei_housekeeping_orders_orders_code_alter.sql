-- =============================================================================
-- 订单号落库（2026-11-28）
-- 背景：订单号 orders_code 原只在部分表出现，主订单与快照都没有该列，
--       导致 C 端列表取不到订单号、详情接口（读快照）也返回 null。
-- 口径：只增列、可回滚；历史数据不回填，保持 NULL，由详情接口回源兜底展示。
-- 目标库：itxinfei_housekeeping_orders_0 / itxinfei_housekeeping_orders_1 / itxinfei_housekeeping_orders_2
--       每库 orders_0/1/2 与 orders_serve_0/1/2，共 3 库 × 6 张 = 18 条 ALTER。
-- 注意：orders 是 ShardingSphere 逻辑表，物理上是各库的分表；每个库里还有
--       同名的遗留空表 `orders` / `orders_serve`，禁止对其执行。
-- 生效条件：ALTER 落库后需重启 orders-manager，ShardingSphere 元数据缓存才刷新。
-- 已执行环境：dev（192.168.20.88）已于 2026-11-28 执行完毕。
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1) itxinfei_housekeeping_orders_0
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_orders_0;

ALTER TABLE orders_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

ALTER TABLE orders_serve_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

-- ---------------------------------------------------------------------------
-- 2) itxinfei_housekeeping_orders_1
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_orders_1;

ALTER TABLE orders_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

ALTER TABLE orders_serve_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

-- ---------------------------------------------------------------------------
-- 3) itxinfei_housekeeping_orders_2
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_orders_2;

ALTER TABLE orders_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

ALTER TABLE orders_serve_0
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_1
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';
ALTER TABLE orders_serve_2
    ADD COLUMN orders_code varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单号（yyyyMMddHHmmss+6位序号）';

-- -----------------------------------------------------------------------------
-- 回滚（如需，按库分别执行；不要对遗留空表 orders / orders_serve 执行）
-- USE itxinfei_housekeeping_orders_0;
--   ALTER TABLE orders_0       DROP COLUMN orders_code;
--   ALTER TABLE orders_1       DROP COLUMN orders_code;
--   ALTER TABLE orders_2       DROP COLUMN orders_code;
--   ALTER TABLE orders_serve_0 DROP COLUMN orders_code;
--   ALTER TABLE orders_serve_1 DROP COLUMN orders_code;
--   ALTER TABLE orders_serve_2 DROP COLUMN orders_code;
-- itxinfei_housekeeping_orders_1 / itxinfei_housekeeping_orders_2 同理。
--
-- 存量说明：新列允许 NULL，历史订单号为空；C 端详情读快照发现为空时回源主表补齐。
-- -----------------------------------------------------------------------------