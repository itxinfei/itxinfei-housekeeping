-- 支付中心 V2：多应用 + 回调重试 + 对账
-- 幂等设计：全部 CREATE TABLE IF NOT EXISTS；pay_channel 加列用 information_schema 判断后动态执行
-- 执行库：xfjz_trade

USE `xfjz_trade`;

-- 1. 支付应用：一个业务项目注册一个应用，一个应用可挂多渠道
CREATE TABLE IF NOT EXISTS `pay_app` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '应用主键',
  `app_key` varchar(64) NOT NULL COMMENT '应用标识，如 xfyl.app / xfjy.app',
  `app_name` varchar(64) NOT NULL COMMENT '应用名称',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户ID，0 表示平台自营',
  `notify_url` varchar(255) DEFAULT NULL COMMENT '业务方支付结果回调地址',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1-启用，0-停用',
  `memo` varchar(200) DEFAULT NULL COMMENT '备注',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_key` (`app_key`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付应用';

-- 2. 业务回调重试队列：渠道回调只管收钱，业务通知靠它送达
CREATE TABLE IF NOT EXISTS `pay_notify_task` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `pay_app_id` bigint NOT NULL COMMENT '支付应用ID',
  `app_key` varchar(64) NOT NULL COMMENT '应用标识（冗余，便于定位）',
  `trading_order_no` bigint NOT NULL COMMENT '交易单号',
  `product_order_no` bigint DEFAULT NULL COMMENT '业务订单号',
  `notify_type` varchar(16) NOT NULL COMMENT 'PAY-支付成功，REFUND-退款成功',
  `notify_url` varchar(255) NOT NULL COMMENT '目标地址',
  `payload` text COMMENT '回调报文（JSON）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0-待发送，1-成功，2-失败待重试，3-已放弃',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数，上限 6',
  `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间（指数退避）',
  `last_error` varchar(500) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_trading_type` (`pay_app_id`, `trading_order_no`, `notify_type`),
  KEY `idx_status_retry` (`status`, `next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务回调重试任务';

-- 3. 渠道对账单：每天每个渠道一行，存原始账单与解析结果
CREATE TABLE IF NOT EXISTS `settle_bill` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bill_date` date NOT NULL COMMENT '账单日期',
  `channel_code` varchar(16) NOT NULL COMMENT '渠道编码',
  `enterprise_id` bigint NOT NULL COMMENT '商户号',
  `total_count` int NOT NULL DEFAULT 0 COMMENT '账单笔数',
  `total_amount` bigint NOT NULL DEFAULT 0 COMMENT '账单总额，分',
  `local_count` int NOT NULL DEFAULT 0 COMMENT '本地笔数',
  `local_amount` bigint NOT NULL DEFAULT 0 COMMENT '本地总额，分',
  `diff_count` int NOT NULL DEFAULT 0 COMMENT '差异笔数',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0-未对账，1-已对账，2-有差异待处理',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_channel_mch` (`bill_date`, `channel_code`, `enterprise_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道对账单';

-- 4. 对账差异明细：人工或自动处理的工单
CREATE TABLE IF NOT EXISTS `settle_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bill_id` bigint NOT NULL COMMENT '对账单ID',
  `bill_date` date NOT NULL,
  `channel_code` varchar(16) NOT NULL,
  `trading_order_no` bigint DEFAULT NULL COMMENT '平台交易单号',
  `channel_trade_no` varchar(64) DEFAULT NULL COMMENT '渠道流水号',
  `diff_type` varchar(32) NOT NULL COMMENT 'LOCAL_ONLY-本地有渠道无；CHANNEL_ONLY-渠道有本地无；AMOUNT_DIFF-金额不一致；STATE_DIFF-状态不一致',
  `local_amount` bigint DEFAULT NULL,
  `channel_amount` bigint DEFAULT NULL,
  `handle_status` tinyint NOT NULL DEFAULT 0 COMMENT '0-待处理，1-已处理，2-忽略',
  `handle_memo` varchar(500) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_bill` (`bill_id`),
  KEY `idx_handle` (`handle_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账差异明细';

-- 5. pay_channel 增加 pay_app_id（一个应用可挂多渠道）
-- 注意：pay_channel 已有 app_id（varchar，存微信 AppID），新列必须命名 pay_app_id，不能复用 app_id
SET @has_app_id := (SELECT COUNT(*) FROM information_schema.columns
                    WHERE table_schema = 'xfjz_trade' AND table_name = 'pay_channel' AND column_name = 'pay_app_id');
SET @ddl := IF(@has_app_id = 0,
  'ALTER TABLE `pay_channel` ADD COLUMN `pay_app_id` bigint DEFAULT NULL COMMENT ''所属支付应用ID，NULL 表示历史数据待回填'' AFTER `id`, ADD INDEX `idx_pay_app_id` (`pay_app_id`)',
  'SELECT ''pay_channel.pay_app_id 已存在，跳过'' AS skipped');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. 预置五个应用（重复执行安全）
INSERT INTO `pay_app` (`app_key`,`app_name`,`tenant_id`,`status`,`memo`)
SELECT 'xfjz.app','心飞家政','0',1,'支付中心本体' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pay_app` WHERE `app_key`='xfjz.app');
INSERT INTO `pay_app` (`app_key`,`app_name`,`tenant_id`,`status`,`memo`)
SELECT 'xfyl.app','心飞扬/心飞引流','0',1,'已接入' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pay_app` WHERE `app_key`='xfyl.app');
INSERT INTO `pay_app` (`app_key`,`app_name`,`tenant_id`,`status`,`memo`)
SELECT 'xfjy.app','心飞交友','0',1,'已接入（MOCK 已实测）' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pay_app` WHERE `app_key`='xfjy.app');
INSERT INTO `pay_app` (`app_key`,`app_name`,`tenant_id`,`status`,`memo`)
SELECT 'xfwm.app','心飞外卖/微商','0',1,'待灰度切换' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pay_app` WHERE `app_key`='xfwm.app');
INSERT INTO `pay_app` (`app_key`,`app_name`,`tenant_id`,`status`,`memo`)
SELECT 'xfjr.app','心飞金融/还款','0',1,'待勘察' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pay_app` WHERE `app_key`='xfjr.app');
