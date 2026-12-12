-- =============================================================================
-- 结算明细增加平台补贴金额列（2026-11-26）
-- 关联：docs/方案设计/07-上门费与权益补贴事实源方案.md §五
-- 口径：只增列、可回滚；不影响存量明细（默认 0）
-- 目标库：itxinfei_housekeeping_trade（单库，非分片）
-- 生效条件：ALTER 只落库不生效业务，需随批 C 代码重打 jar 后才改变行为
-- =============================================================================
-- 背景：item_type=5（平台补贴）明细不能影响结算单 gross / net（服务者应结）——
-- 红线要求「补贴不影响服务者收入」。因此该类型行的 gross/commission/net 恒为 0，
-- 金额单独放 subsidy_amount，复算口径：
--     settlement.platform_subsidy = Σ(settlement_item.subsidy_amount where item_type=5)
-- =============================================================================

USE itxinfei_housekeeping_trade;

ALTER TABLE settlement_item
    ADD COLUMN subsidy_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00
        COMMENT '平台补贴金额（item_type=5 专用；该类型行 gross/commission/net 恒为 0）';

-- -----------------------------------------------------------------------------
-- 回滚：
-- USE itxinfei_housekeeping_trade; ALTER TABLE settlement_item DROP COLUMN subsidy_amount;
--
-- 存量说明：历史次卡单在兜底逻辑上线前没有 item_type=5 明细，不回补、不凭猜造数；
-- 需要时按 AC-07-004 口径在出单时用 discountAmount 现算。
-- -----------------------------------------------------------------------------