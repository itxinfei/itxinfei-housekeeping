-- ============================================================================
-- 04-xxl-job-seed.sql —— 心飞上门维修各服务调度执行器组与定时任务种子
--
-- 背景：心飞上门维修的 8 个服务各自挂独立 xxl-job 执行器组。执行器组按 appname 聚合，
--       同一 appname 下路由策略 FIRST 会挑到不含该 handler 的实例，因此一个服务
--       一个组，不要合并。
--
-- 前置条件：
--   1. xxl_job 库已由 xxl-job-admin 初始化（同库还有其他项目的执行器组，本脚本
--      只插入 id 5–12 这 8 组，不触碰其他数据）
--   2. 服务启动参数 --xxl-job.access-token 的值必须与下表 access_token 一致，
--      否则 3.5.0 以上版本校验不通过、任务不会下发
--
-- 执行方式：
--   mysql -h<host> -uroot -p < deploy/mysql-init/04-xxl-job-seed.sql
--
-- 组与服务的对应关系（端口为执行器端口，非业务端口）：
--   5  itxinfei-housekeeping-executor          orders-seize     19991  抢单同步/超时转派单/停抢单
--   6  itxinfei-housekeeping-orders-manager    orders-manager   19992  取消/退款/售后/清理
--   7  itxinfei-housekeeping-orders-dispatch   orders-dispatch  19993  自动派单/停派单
--   8  itxinfei-housekeeping-trade             trade            19994  交易/退款/对账/结算/保险
--   9  itxinfei-housekeeping-customer          customer         19995  MQ 重发/用户注销
--   10 itxinfei-housekeeping-foundations       foundations      19996  区域/城市/热门服务缓存、ES 对账
--   11 itxinfei-housekeeping-market            market           19997  活动/优惠券
--   12 itxinfei-housekeeping-orders-history    orders-history   19998  数据统计/历史归档
-- ============================================================================

USE `xxl_job`;

-- ---------------------------------------------------------------------------
-- 一、执行器组
-- 已存在同名 appname 时只补 access_token / name，不动注册列表（address_list
-- 由执行器启动自动上报，手工写死反而会指向已下线实例）
-- ---------------------------------------------------------------------------
INSERT INTO `xxl_job_group` (`id`, `app_name`, `name`, `address_type`, `address_list`, `access_token`)
VALUES
  (5,  'itxinfei-housekeeping-executor',        '心飞上门维修执行器',       0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (6,  'itxinfei-housekeeping-orders-manager',  '心飞上门维修-订单管理',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (7,  'itxinfei-housekeeping-orders-dispatch', '心飞上门维修-派单调度',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (8,  'itxinfei-housekeeping-trade',           '心飞上门维修-交易支付',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (9,  'itxinfei-housekeeping-customer',        '心飞上门维修-用户中心',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (10, 'itxinfei-housekeeping-foundations',     '心飞上门维修-基础数据',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (11, 'itxinfei-housekeeping-market',          '心飞上门维修-营销活动',     0, NULL, 'itxinfei_housekeeping_job_token_2026'),
  (12, 'itxinfei-housekeeping-orders-history',  '心飞上门维修-历史归档',     0, NULL, 'itxinfei_housekeeping_job_token_2026')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `access_token` = VALUES(`access_token`);

-- ---------------------------------------------------------------------------
-- 二、定时任务（29 条）
-- 用 INSERT IGNORE：id 已存在时跳过，避免覆盖线上已调过的 cron / 参数。
-- trigger_last_time / trigger_next_time 固定写 0，由调度中心重新计算。
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO `xxl_job_info` (
  `id`, `job_group`, `name`, `author`, `alarm_email`,
  `schedule_type`, `schedule_conf`, `misfire_strategy`,
  `executor_route_strategy`, `executor_handler`, `executor_param`,
  `executor_block_strategy`, `executor_timeout`, `executor_fail_retry_count`,
  `glue_type`, `glue_source`, `glue_remark`, `glue_updatetime`, `child_jobid`,
  `trigger_status`, `trigger_last_time`, `trigger_next_time`, `add_time`, `update_time`
)
VALUES
  (6,5,'抢单同步','system','','CRON','0/10 * * * * ?','DO_NOTHING','FIRST','seizeSyncJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:20:00','',1,0,0,'2026-11-26 21:20:48','2026-11-26 21:20:48'),
  (7,5,'抢单超时转派单','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','seizeTimeoutIntoDispatchPoolJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (8,5,'到达服务时间停止抢单','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','arriveServeStartTimeStopSeizeJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (9,7,'自动派单','system','','CRON','0/30 * * * * ?','DO_NOTHING','FIRST','dispatch','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (10,7,'到达服务时间停止派单','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','arriveServeStartTimeStopDispatchJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (11,6,'超时未支付取消','system','','CRON','0 0/5 * * * ?','DO_NOTHING','FIRST','cancelOverTimePayOrder','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (12,6,'退款处理','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','handleRefundOrders','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (13,6,'自动评价','system','','CRON','0 0 2 * * ?','DO_NOTHING','FIRST','autoEvaluate','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (14,6,'派单超时取消','system','','CRON','0 0/5 * * * ?','DO_NOTHING','FIRST','cancelDispatchOverTimeOrders','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (15,6,'售后SLA扫描','system','','CRON','0 0 9 * * ?','DO_NOTHING','FIRST','afterSaleSlaScan','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (16,6,'删除完成订单','system','','CRON','0 0 3 * * ?','DO_NOTHING','FIRST','deleteFinishedOrders','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (17,6,'删除完成服务单','system','','CRON','0 0 4 * * ?','DO_NOTHING','FIRST','deleteFinishedOrdersServe','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (18,8,'交易状态同步','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','tradingJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (19,8,'退款任务','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','refundJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (20,8,'每日对账','system','','CRON','0 0 1 * * ?','DO_NOTHING','FIRST','reconcileJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (21,8,'结算任务','system','','CRON','0 0 2 * * ?','DO_NOTHING','FIRST','settlementJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (22,8,'保险任务','system','','CRON','0 0 3 * * ?','DO_NOTHING','FIRST','insuranceJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (23,9,'MQ异常重发','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','rabbitmqErrorMsgPullAndResend','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (24,9,'用户注销处理','system','','CRON','0 0 4 * * ?','DO_NOTHING','FIRST','cancelCommonUserJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (25,10,'区域缓存同步','system','','CRON','0 0/10 * * * ?','DO_NOTHING','FIRST','activeRegionCacheSync','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (26,10,'城市服务缓存同步','system','','CRON','0 0/10 * * * ?','DO_NOTHING','FIRST','cityServeCacheSync','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (27,10,'热门服务缓存同步','system','','CRON','0 0/10 * * * ?','DO_NOTHING','FIRST','hotServeCacheSync','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (28,10,'ES对账','system','','CRON','0 0 1 * * ?','DO_NOTHING','FIRST','esReconcileJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (29,11,'活动状态更新','system','','CRON','0 0/1 * * * ?','DO_NOTHING','FIRST','updateActivityStatus','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (30,11,'优惠券过期处理','system','','CRON','0 0 1 * * ?','DO_NOTHING','FIRST','processExpireCoupon','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (31,11,'优惠券抢单同步','system','','CRON','0/10 * * * * ?','DO_NOTHING','FIRST','couponSeizeSyncJob','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (32,11,'活动预热库存','system','','CRON','0 0 0 * * ?','DO_NOTHING','FIRST','activityPreHeatStock','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (33,12,'数据统计','system','','CRON','0 0 1 * * ?','DO_NOTHING','FIRST','statAndSaveData','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50'),
  (34,12,'历史订单迁移','system','','CRON','0 0 2 * * ?','DO_NOTHING','FIRST','migrateHistoryOrders','','SERIAL_EXECUTION',0,0,'BEAN','','','2026-11-26 21:25:00','',1,0,0,'2026-11-26 21:24:50','2026-11-26 21:24:50');

-- ---------------------------------------------------------------------------
-- 三、执行后自查（应全部为 1）
-- SELECT job_group, COUNT(*), SUM(trigger_status) FROM xxl_job_info
--   WHERE job_group BETWEEN 5 AND 12 GROUP BY job_group;
--
-- 若某服务日志没有 "xxl-job config init"，检查：
--   1. 是否加了 --xxl-job.enable=true（默认关）
--   2. --xxl-job.executor.app-name 是否与上面 appname 完全一致
--   3. --xxl-job.access-token 是否与本表 access_token 一致
-- ---------------------------------------------------------------------------
