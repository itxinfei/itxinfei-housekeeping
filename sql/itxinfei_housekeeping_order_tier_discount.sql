-- =============================================================================
-- 阶梯折扣（S3-A2，2026-11-26）
-- 关联：docs/需求文档/19-Sprint3-施工单-次卡权益零预付与合规落地.md 第三/五章
-- 口径：只增列、可回滚；禁止重建表、禁止改库名/账号；存量订单默认无折扣不受影响
-- 目标库：itxinfei_housekeeping_orders_0 / _1 / _2（orders_0/_1/_2 三张物理分表各执行一次）、
--         itxinfei_housekeeping_orders_history（history_orders）
--         itxinfei_housekeeping_foundations（sys_config 参数中心 6 个 key）
-- 注意：orders 是 ShardingSphere 逻辑表，物理上每个库有 orders_0/1/2 三张分表，
--       必须按【3 库 × 3 分表 = 9 张】逐张执行；禁止对遗留空表 orders 执行。
-- 执行后：需重打 itxinfei-housekeeping-orders-manager 与 itxinfei-housekeeping-market jar 才改变计价行为
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1) orders 三库九分表：折扣快照四字段
-- ---------------------------------------------------------------------------

-- 1.1) itxinfei_housekeeping_orders_0
USE itxinfei_housekeeping_orders_0;
ALTER TABLE orders_0
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_1
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_2
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';

-- 1.2) itxinfei_housekeeping_orders_1
USE itxinfei_housekeeping_orders_1;
ALTER TABLE orders_0
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_1
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_2
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';

-- 1.3) itxinfei_housekeeping_orders_2
USE itxinfei_housekeeping_orders_2;
ALTER TABLE orders_0
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_1
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';
ALTER TABLE orders_2
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';

-- ---------------------------------------------------------------------------
-- 2) 历史订单库：同四列（归档后对账/复算口径一致）
-- ---------------------------------------------------------------------------
USE itxinfei_housekeeping_orders_history;
ALTER TABLE history_orders
    ADD COLUMN tier_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '阶梯折扣率快照（S3-A2，1.0000=无）',
    ADD COLUMN pass_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '权益包折扣率快照（S3-A2，1.0000=未用包）',
    ADD COLUMN applied_rate DECIMAL(5,4) NOT NULL DEFAULT 1.0000 COMMENT '实际生效折扣率=min(阶梯,权益包)（S3-A2）',
    ADD COLUMN service_fee_after DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '折后服务费（对账复算用）';

-- ---------------------------------------------------------------------------
-- 3) 参数中心（itxinfei_housekeeping_foundations.sys_config）：阶梯折扣 6 个 key
--    与 19 施工单默认档位一致；ON DUPLICATE 保证可重复执行
-- ---------------------------------------------------------------------------
-- uk_key_scope(config_key, scope_type, scope_value) 对 scope_value 为 NULL 的行不去重，
-- 所以不能用 ON DUPLICATE KEY UPDATE，改为 NOT EXISTS 守卫：已存在（含人工改过的值）就不动。
USE itxinfei_housekeeping_foundations;
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000001, 'marketing.pass.tier.enabled', 'GLOBAL', NULL, 'true', 'BOOL', 'false', '阶梯折扣开关',
       '关闭时下单不打折、my 接口返回 1.0000', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.enabled' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000002, 'marketing.pass.tier.windowMonths', 'GLOBAL', NULL, '12', 'INT', '12', '阶梯统计窗口（月）',
       '近 N 个月完成单量定档', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.windowMonths' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000003, 'marketing.pass.tier.threshold.t1', 'GLOBAL', NULL, '3', 'INT', '3', '一档门槛（完成单量）',
       '达到即享 t1 折扣', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.threshold.t1' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000004, 'marketing.pass.tier.threshold.t2', 'GLOBAL', NULL, '8', 'INT', '8', '二档门槛（完成单量）',
       '达到即享 t2 折扣', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.threshold.t2' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000005, 'marketing.pass.tier.threshold.t3', 'GLOBAL', NULL, '15', 'INT', '15', '三档门槛（完成单量）',
       '达到即享 t3 折扣', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.threshold.t3' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000006, 'marketing.pass.tier.rate.t1', 'GLOBAL', NULL, '0.95', 'DECIMAL', '0.95', '一档折扣率',
       '如 0.95 表示九五折', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.rate.t1' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000007, 'marketing.pass.tier.rate.t2', 'GLOBAL', NULL, '0.90', 'DECIMAL', '0.90', '二档折扣率',
       '如 0.90 表示九折', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.rate.t2' AND c.scope_type = 'GLOBAL');
INSERT INTO sys_config
(id, config_key, scope_type, scope_value, value, value_type, default_value, name_cn, description, impact, status, create_time)
SELECT 2125900000000000008, 'marketing.pass.tier.rate.t3', 'GLOBAL', NULL, '0.85', 'DECIMAL', '0.85', '三档折扣率',
       '如 0.85 表示八五折', '下单计价', 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_config c WHERE c.config_key = 'marketing.pass.tier.rate.t3' AND c.scope_type = 'GLOBAL');