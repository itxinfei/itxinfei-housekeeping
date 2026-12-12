-- OP-EVL-002 评价举报处理字段增量（itxinfei_housekeeping_customer 库）
-- 老库执行；新建库见 itxinfei_housekeeping_customer.sql 全量建表，列已包含。
-- 幂等：MySQL 8 不支持 ADD COLUMN IF NOT EXISTS，重复执行前请确认列已存在。

ALTER TABLE `evaluation_report`
  ADD COLUMN `report_pictures` varchar(1024) DEFAULT NULL COMMENT '举报图片（逗号分隔）' AFTER `status`,
  ADD COLUMN `handle_by` varchar(64) DEFAULT NULL COMMENT '处理人id' AFTER `report_pictures`,
  ADD COLUMN `handle_name` varchar(64) DEFAULT NULL COMMENT '处理人姓名' AFTER `handle_by`,
  ADD COLUMN `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理说明' AFTER `handle_name`,
  ADD COLUMN `handle_result` tinyint DEFAULT NULL COMMENT '处理结果：1 隐藏评价/警告用户，2 驳回举报' AFTER `handle_remark`,
  ADD COLUMN `handle_time` datetime DEFAULT NULL COMMENT '处理时间' AFTER `handle_result`;

ALTER TABLE `evaluation_report`
  MODIFY COLUMN `status` tinyint NOT NULL DEFAULT '0' COMMENT '处理状态，0：待处理，1：已处理，2：驳回举报';