-- ============================================================================
-- 02-drop-legacy-empty-orders.sql
-- 清理分库改造前的遗留空表 orders（itxinfei_housekeeping_orders_0 / _1 / _2）
--
-- 背景：分库分表改造前，每个订单库各有一张单表 orders；改造后订单写入
--       itxinfei_housekeeping_orders_${0..2}.orders_${0..2}，这张单表不再被 ShardingSphere
--       路由（shardingsphere-jdbc-*.yml 只配置 actualDataNodes=...orders_${0..2}），
--       改造完成后恒为 0 行。留着它容易让人在手工执行 DDL/初始化脚本时误操作
--       （例如此前 sql/itxinfei_housekeeping_orders_*.sql 曾包含它的建表语句）。
--
-- 处理：2026-11-26 确认三库该表均为 0 行且无外键/触发器引用后 DROP。
--       执行前已用 SHOW CREATE TABLE orders 留档，留档结构见本文件末尾注释。
--
-- 影响面：仅删除三个测试/开发库中的空表，不涉及任何数据；分表 orders_0..orders_10 不受影响。
-- 使用方式：分别在 itxinfei_housekeeping_orders_0、itxinfei_housekeeping_orders_1、itxinfei_housekeeping_orders_2 中执行（可重复执行）。
-- ============================================================================

DROP TABLE IF EXISTS `orders`;
-- ↑ 注意：这条语句要在三个库里分别执行，不是只执行一次

-- ============================================================================
-- 留档：2026-11-26 DROP 前的 SHOW CREATE TABLE orders（itxinfei_housekeeping_orders_0/_1/_2 三库结构一致）
-- ============================================================================
/*
CREATE TABLE `orders` (
  `id` bigint NOT NULL COMMENT '订单id',
  `user_id` bigint NOT NULL COMMENT '订单所属人',
  `serve_type_id` bigint DEFAULT NULL COMMENT '服务类型id',
  `serve_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务类型名称',
  `serve_item_id` bigint NOT NULL COMMENT '服务项id',
  `serve_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务项名称',
  `serve_item_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务项图片',
  `unit` int DEFAULT NULL COMMENT '服务单位',
  `serve_id` bigint NOT NULL COMMENT '服务id',
  `orders_status` int NOT NULL COMMENT '订单状态，0：待支付，100：派单中，200：待服务，300：服务中，400：待评价，500：订单完成，600：已取消，700：已关闭',
  `pay_status` int DEFAULT NULL COMMENT '支付状态，0：待支付，1：支付成功，2：已关闭，3：退款成功',
  `refund_status` int DEFAULT NULL COMMENT '退款状态 1退款中 2退款成功 3退款失败',
  `price` decimal(10,2) NOT NULL COMMENT '单价',
  `pur_num` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `real_pay_amount` decimal(10,2) NOT NULL COMMENT '实际支付金额',
  `discount_amount` decimal(10,2) NOT NULL COMMENT '优惠金额',
  `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '城市编码',
  `serve_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务详细地址',
  `contacts_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人手机号',
  `contacts_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人姓名',
  `serve_start_time` datetime NOT NULL COMMENT '服务开始时间',
  `lon` double(10,5) DEFAULT NULL COMMENT '经度',
  `lat` double(10,5) DEFAULT NULL COMMENT '纬度',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `evaluation_time` datetime DEFAULT NULL COMMENT '评价时间',
  `evaluation_status` int NOT NULL DEFAULT '0' COMMENT '评价状态 0:未评价  1:已评价',
  `trading_order_no` bigint DEFAULT NULL COMMENT '支付服务交易单号',
  `transaction_id` varchar(50) DEFAULT NULL COMMENT '第三方支付的交易号',
  `refund_no` bigint DEFAULT NULL COMMENT '支付服务退款单号',
  `refund_id` varchar(50) DEFAULT NULL COMMENT '第三方支付的退款单号',
  `trading_channel` varchar(50) DEFAULT NULL COMMENT '支付渠道',
  `display` int DEFAULT '1' COMMENT '用户端是否展示，1：展示，0：隐藏',
  `sort_by` bigint DEFAULT NULL COMMENT '排序字段，serve_start_time秒级时间戳+订单id后六位',
  `real_serve_end_time` datetime DEFAULT NULL COMMENT '实际服务完成时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `coupon_id` bigint DEFAULT NULL COMMENT '使用的优惠券id（GAP-SET-001 交易快照）',
  `pass_id` bigint DEFAULT NULL COMMENT '使用的次卡id（MK-CARD-001 核销快照）',
  `visit_fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '本单上门费快照（下单时从服务项复制）',
  `pass_discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '次卡折扣中平台承担部分（结算 item_type=5 读）',
  `free_visit_fee_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '免掉的上门费（平台承担，结算 item_type=5 读）',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `query_index_0` (`orders_status`,`user_id`,`display`,`sort_by` DESC),
  KEY `query_index_1` (`user_id`,`display`,`sort_by` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='订单表';
*/
