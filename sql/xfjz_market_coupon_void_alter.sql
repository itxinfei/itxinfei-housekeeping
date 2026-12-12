-- OP-CPN-003 运营手动作废券留痕字段增量（itxinfei_housekeeping_market 库）
-- 老库执行；新建库见 itxinfei_housekeeping_market.sql 全量建表，列已包含。
-- 幂等：MySQL 8 不支持 ADD COLUMN IF NOT EXISTS，重复执行前请确认列已存在。

ALTER TABLE `coupon`
  ADD COLUMN `void_reason` varchar(255) DEFAULT NULL COMMENT '作废原因（运营手动作废时写入）' AFTER `status`,
  ADD COLUMN `void_by` varchar(64) DEFAULT NULL COMMENT '作废操作人id' AFTER `void_reason`,
  ADD COLUMN `void_name` varchar(64) DEFAULT NULL COMMENT '作废操作人姓名' AFTER `void_by`,
  ADD COLUMN `void_time` datetime DEFAULT NULL COMMENT '作废时间' AFTER `void_name`;

ALTER TABLE `coupon`
  MODIFY COLUMN `status` tinyint NOT NULL COMMENT '优惠券状态，1:未使用，2:已使用，3:已过期，4:已作废';