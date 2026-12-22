-- ============================================================================
-- 03-undo-log.sql —— 为 itxinfei-housekeeping 各业务库补 Seata AT 模式所需的 undo_log 表
--
-- 背景：服务开启 Seata 自动数据源代理（seata.enable-auto-data-source-proxy，默认
--   true）时，DataSourceProxy 启动会检查业务库里的 undo_log 表。缺表会直接抛
--   TableNotFoundException 导致服务起不来，典型报错：
--     ShardingSphereDataSource ... Table or view 'undo_log' does not exist
--
-- 现状：itxinfei_housekeeping_orders_0 / _1 / _2 内建了 undo_log；itxinfei_housekeeping_orders_history、
--   itxinfei_housekeeping_customer、itxinfei_housekeeping_foundations 曾缺失。history 当时用
--   --seata.enable-auto-data-source-proxy=false 绕过启动，属于临时手段，
--   补表后应去掉该参数，否则该服务的本地事务不会被 Seata 托管。
--
-- 执行方式（幂等，已存在的库跳过）：
--   mysql -h<host> -uxfjz -p < deploy/mysql-init/03-undo-log.sql
-- ============================================================================

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_orders_0`.`undo_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint NOT NULL,
  `xid` varchar(100) NOT NULL,
  `context` varchar(128) NOT NULL,
  `rollback_info` longblob NOT NULL,
  `log_status` int NOT NULL,
  `log_created` datetime NOT NULL,
  `log_modified` datetime NOT NULL,
  `ext` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb3;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_orders_1`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_orders_2`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_orders_history`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_customer`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_foundations`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_market`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

CREATE TABLE IF NOT EXISTS `itxinfei_housekeeping_trade`.`undo_log` LIKE `itxinfei_housekeeping_orders_0`.`undo_log`;

-- 自查：应返回 8 行（itxinfei_housekeeping_orders 是 ShardingSphere 逻辑库名，不是实体库，不要建）
-- SELECT table_schema FROM information_schema.tables
--   WHERE table_name = 'undo_log' AND table_schema LIKE 'itxinfei\_housekeeping\_%';
