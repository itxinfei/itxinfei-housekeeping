-- =============================================================================
-- 券分摊快照前置：券发行方落库 + 实抵额（2026-11-25）
-- 关联：docs/方案设计/06-券分摊快照落地方案.md
-- 口径：只增列、可回滚；禁止重建表、禁止改库名/账号
-- 目标库：itxinfei_housekeeping_market（单库，非分片）
-- 执行顺序：先 coupon 后 activity；执行后核对 SHOW COLUMNS
-- =============================================================================

USE itxinfei_housekeeping_market;

-- 1) 券：发行方 + 实际抵扣额（核销时写、回退时清）
ALTER TABLE coupon
    ADD COLUMN issuer_type TINYINT NOT NULL DEFAULT 1 COMMENT '券发行方 1平台 2机构',
    ADD COLUMN issuer_id BIGINT DEFAULT NULL COMMENT '发行机构id（issuer_type=2 时必填，平台券为NULL）',
    ADD COLUMN used_amount DECIMAL(10,2) DEFAULT NULL COMMENT '本券实际抵扣额（核销时写入，回退清空）';

-- 2) 活动：来源方 + 发行机构（发券时复制到 coupon）
ALTER TABLE activity
    ADD COLUMN source_type TINYINT NOT NULL DEFAULT 1 COMMENT '活动来源 1平台 2机构',
    ADD COLUMN institution_id BIGINT DEFAULT NULL COMMENT '发行机构id（source_type=2 时必填）';

-- 3) biz_snapshot 不增物理列：coupon_paid / coupon_issuer / coupon_share_rate
--    由 OrderSnapshotDTO 属性序列化进 biz_data（分片键随订单 db_shard_id）。

-- -----------------------------------------------------------------------------
-- 回滚（如需）
-- ALTER TABLE coupon  DROP COLUMN issuer_type, DROP COLUMN issuer_id, DROP COLUMN used_amount;
-- ALTER TABLE activity DROP COLUMN source_type, DROP COLUMN institution_id;
--
-- 存量说明：历史未使用券 issuer_type 默认 1（平台券），符合红线“缺失按平台券处理并告警”；
-- 若需回溯标记机构活动券，另出行级 UPDATE（依赖运营台账，勿凭猜）。
-- -----------------------------------------------------------------------------