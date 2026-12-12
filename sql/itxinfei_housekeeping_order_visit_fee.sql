-- =============================================================================
-- 上门费与权益补贴事实源（2026-11-26）
-- 关联：docs/方案设计/07-上门费与权益补贴事实源方案.md
-- 口径：只增列、可回滚；禁止重建表、禁止改库名/账号；存量默认 0 不受影响
-- 目标库：itxinfei_housekeeping_foundations（serve_item）、itxinfei_housekeeping_market（pass_*）、
--         itxinfei_housekeeping_orders_0 / itxinfei_housekeeping_orders_1 / itxinfei_housekeeping_orders_2（orders，三张物理分片表各执行一次）
-- 执行顺序：先 foundations/market，再三张 orders；执行后核对 SHOW COLUMNS
-- 生效条件：ALTER 只落库不生效业务，需随批 B/C 代码重打 jar 后才改变行为
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1) foundations 库：服务项每单上门费
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_foundations;

ALTER TABLE serve_item
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '每单上门费（0 表示不收，按单不按件）';

-- ---------------------------------------------------------------------------
-- 2) market 库：次卡免上门费权益 + 核销流水拆分
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_market;

ALTER TABLE pass_template
    ADD COLUMN free_visit_fee TINYINT NOT NULL DEFAULT 0 COMMENT '1 免上门费';

ALTER TABLE pass_user
    ADD COLUMN free_visit_fee TINYINT NOT NULL DEFAULT 0 COMMENT '免上门费快照（发放时从模板复制）';

ALTER TABLE pass_write_off
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本次核销免掉的上门费';

-- ---------------------------------------------------------------------------
-- 3) orders 库：订单侧三字段快照
--    注意：orders 是 ShardingSphere 逻辑表，物理上是每个库里的
--    orders_0 / orders_1 / orders_2 三张分表，且各库都有一张同名的遗留空表
--    `orders`（非分表，禁止对其执行）。所以必须按【3 库 × 3 分表 = 9 张】
--    逐张执行，共 9 条 ALTER。不要 USE itxinfei_housekeeping_orders 整体执行。
-- ---------------------------------------------------------------------------

-- 3.1) itxinfei_housekeeping_orders_0 的三张分表
USE itxinfei_housekeeping_orders_0;
ALTER TABLE orders_0
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_1
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_2
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';

-- 3.2) itxinfei_housekeeping_orders_1 的三张分表
USE itxinfei_housekeeping_orders_1;
ALTER TABLE orders_0
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_1
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_2
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';

-- 3.3) itxinfei_housekeeping_orders_2 的三张分表
USE itxinfei_housekeeping_orders_2;
ALTER TABLE orders_0
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_1
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';
ALTER TABLE orders_2
    ADD COLUMN visit_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '本单上门费快照（下单时从服务项复制）',
    ADD COLUMN pass_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
    ADD COLUMN free_visit_fee_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）';

-- -----------------------------------------------------------------------------
-- 回滚（如需，按库分别执行）
-- USE itxinfei_housekeeping_foundations; ALTER TABLE serve_item DROP COLUMN visit_fee;
-- USE itxinfei_housekeeping_market;
--   ALTER TABLE pass_template DROP COLUMN free_visit_fee;
--   ALTER TABLE pass_user    DROP COLUMN free_visit_fee;
--   ALTER TABLE pass_write_off DROP COLUMN free_visit_fee_amount;
-- USE itxinfei_housekeeping_orders_0; ALTER TABLE orders_0 DROP COLUMN visit_fee, DROP COLUMN pass_discount_amount, DROP COLUMN free_visit_fee_amount;
--                        ALTER TABLE orders_1 DROP COLUMN visit_fee, DROP COLUMN pass_discount_amount, DROP COLUMN free_visit_fee_amount;
--                        ALTER TABLE orders_2 DROP COLUMN visit_fee, DROP COLUMN pass_discount_amount, DROP COLUMN free_visit_fee_amount;
-- USE itxinfei_housekeeping_orders_1; （同上，对 orders_0 / orders_1 / orders_2 各执行一次）
-- USE itxinfei_housekeeping_orders_2; （同上，对 orders_0 / orders_1 / orders_2 各执行一次）
--
-- 存量说明：新列全部 NOT NULL DEFAULT 0。历史订单没有上门费概念，
-- discountAmount 含义不变；结算对老次卡单按 discountAmount 兜底（见 07 方案 §五）。
-- 禁止凭猜回填历史单的 visit_fee / 补贴拆分。
-- -----------------------------------------------------------------------------