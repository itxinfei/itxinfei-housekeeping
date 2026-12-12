/*
Navicat MySQL Data Transfer

Source Server         : 192.168.101.68
Source Server Version : 80026
Source Host           : 192.168.101.68:3306
Source Database       : itxinfei_housekeeping_orders

Target Server Type    : MYSQL
Target Server Version : 80026
File Encoding         : 65001

Date: 2024-08-24 21:16:27
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for biz_snapshot
-- ----------------------------
DROP TABLE IF EXISTS `biz_snapshot`;
CREATE TABLE `biz_snapshot` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `state_machine_name` varchar(50) DEFAULT NULL COMMENT '状态机名称',
  `biz_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '业务id',
  `db_shard_id` bigint DEFAULT NULL COMMENT '分库键',
  `state` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '状态代码',
  `biz_data` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '业务数据',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1720003502429724673 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='业务数据快照';

-- ----------------------------
-- Records of biz_snapshot
-- ----------------------------
INSERT INTO `biz_snapshot` VALUES ('1705852652602122240', null, 'test101', '1', 'NO_PAY', '{}', '2023-09-24 07:53:15', '2023-09-24 07:53:15');
INSERT INTO `biz_snapshot` VALUES ('1705854135619817472', null, '101', '1', 'NO_PAY', '{}', '2023-09-24 07:59:08', '2023-09-24 07:59:08');
INSERT INTO `biz_snapshot` VALUES ('1705857303472787456', null, '101', '1', 'DISPATCHING', '{}', '2023-09-24 08:11:44', '2023-09-24 08:11:44');
INSERT INTO `biz_snapshot` VALUES ('1705863039749840896', null, '102', '1', 'NO_PAY', '{}', '2023-09-24 08:34:31', '2023-09-24 08:34:31');
INSERT INTO `biz_snapshot` VALUES ('1705863040399958016', null, '102', '1', 'DISPATCHING', '{}', '2023-09-24 08:34:31', '2023-09-24 08:34:31');
INSERT INTO `biz_snapshot` VALUES ('1719546870495191040', 'order', '103', '1', 'NO_PAY', '{\"ordersStatus\":0,\"id\":103}', '2023-11-01 02:49:12', '2023-11-01 02:49:12');
INSERT INTO `biz_snapshot` VALUES ('1719556750190964736', 'order', '104', '1', 'NO_PAY', '{\"ordersStatus\":0,\"id\":104}', '2023-11-01 03:28:27', '2023-11-01 03:28:27');
INSERT INTO `biz_snapshot` VALUES ('1719556750425845760', 'order', '104', '1', 'DISPATCHING', '{\"ordersStatus\":100,\"id\":104}', '2023-11-01 03:28:27', '2023-11-01 03:28:27');
INSERT INTO `biz_snapshot` VALUES ('1719608234639110144', 'order', '2311010000000000012', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698912000000,\"id\":2311010000000000012,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698792780000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698792780000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 06:53:02', '2023-11-01 06:53:02');
INSERT INTO `biz_snapshot` VALUES ('1719706855187431424', 'order', '2311010000000000013', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698944400000,\"id\":2311010000000000013,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698816293000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698816293000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 13:24:55', '2023-11-01 13:24:55');
INSERT INTO `biz_snapshot` VALUES ('1719708224141258752', 'order', '2311010000000000014', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698946200000,\"id\":2311010000000000014,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698816619000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698816619000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 13:30:22', '2023-11-01 13:30:22');
INSERT INTO `biz_snapshot` VALUES ('1719712036755095552', 'order', '2311010000000000015', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698948000000,\"id\":2311010000000000015,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698817528000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698817528000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 13:45:31', '2023-11-01 13:45:31');
INSERT INTO `biz_snapshot` VALUES ('1719714496093671424', 'order', '2311010000000000015', '1716346406098296832', 'DISPATCHING', '{\"tradingChannel\":\"WECHAT_PAY\",\"ordersStatus\":100,\"payTime\":1698846855911,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"thirdOrderId\":\"4200001991202311013890714230\",\"realPayAmount\":1,\"serveStartTime\":1698948000000,\"id\":2311010000000000015,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698817528000,\"userId\":1716346406098296832,\"tradingOrderNo\":1719712050370170881,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698817528000,\"payStatus\":4,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 13:55:17', '2023-11-01 13:55:17');
INSERT INTO `biz_snapshot` VALUES ('1719716662040608768', 'order', '2311010000000000016', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1699030800000,\"id\":2311010000000000016,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698818631000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698818631000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 14:03:53', '2023-11-01 14:03:53');
INSERT INTO `biz_snapshot` VALUES ('1719717256289599488', 'order', '2311010000000000017', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698951600000,\"id\":2311010000000000017,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698818775000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698818775000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 14:06:15', '2023-11-01 14:06:15');
INSERT INTO `biz_snapshot` VALUES ('1719717761527070720', 'order', '2311010000000000018', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698859800000,\"id\":2311010000000000018,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698818896000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698818896000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 14:08:16', '2023-11-01 14:08:16');
INSERT INTO `biz_snapshot` VALUES ('1719718371076882432', 'order', '2311010000000000019', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1699029000000,\"id\":2311010000000000019,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698819041000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698819041000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-01 14:10:41', '2023-11-01 14:10:41');
INSERT INTO `biz_snapshot` VALUES ('1719887688292659200', 'order', '2311020000000000018', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1699124400000,\"id\":2311020000000000018,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698888202000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698888202000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-02 09:23:25', '2023-11-02 09:23:25');
INSERT INTO `biz_snapshot` VALUES ('1719898030552936448', 'order', '2311020000000000019', '1716346406098296832', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698951600000,\"id\":2311020000000000019,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698890670000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698890670000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-02 10:04:30', '2023-11-02 10:04:30');
INSERT INTO `biz_snapshot` VALUES ('1719898140426924032', 'order', '2311020000000000019', '1716346406098296832', 'DISPATCHING', '{\"tradingChannel\":\"WECHAT_PAY\",\"ordersStatus\":100,\"payTime\":1698890645475,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"thirdOrderId\":\"4200001982202311024760791736\",\"realPayAmount\":1,\"serveStartTime\":1698951600000,\"id\":2311020000000000019,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698890670000,\"userId\":1716346406098296832,\"tradingOrderNo\":1719898040573366274,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698890670000,\"payStatus\":4,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-02 10:04:57', '2023-11-02 10:04:57');
INSERT INTO `biz_snapshot` VALUES ('1720002980352122880', 'order', '2311020000000000020', '1', 'NO_PAY', '{\"ordersStatus\":0,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"realPayAmount\":1,\"serveStartTime\":1698942600000,\"id\":2311020000000000020,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698915693000,\"userId\":1716346406098296832,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698915693000,\"payStatus\":2,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-02 17:01:36', '2023-11-02 17:01:36');
INSERT INTO `biz_snapshot` VALUES ('1720003502429724672', 'order', '2311020000000000020', '1', 'DISPATCHING', '{\"tradingChannel\":\"WECHAT_PAY\",\"ordersStatus\":100,\"payTime\":1698915765729,\"cityCode\":\"010\",\"serveItemName\":\"日常保洁\",\"serveId\":1693815624114970626,\"discountAmount\":0,\"lon\":\"113.83892\",\"serveAddress\":\"河南省郑州市金水区花园路农业路口\",\"contactsName\":\"苗先生\",\"serveItemId\":1685894105234755585,\"price\":1,\"serveItemImg\":\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png\",\"thirdOrderId\":\"4200001993202311024603167035\",\"realPayAmount\":1,\"serveStartTime\":1698942600000,\"id\":2311020000000000020,\"lat\":\"34.57203\",\"serveTypeId\":1678649931106705409,\"updateTime\":1698915693000,\"userId\":1716346406098296832,\"tradingOrderNo\":1720003382166687746,\"totalAmount\":1,\"unit\":1,\"contactsPhone\":\"13333333333\",\"createTime\":1698915693000,\"payStatus\":4,\"purNum\":1,\"serveTypeName\":\"保洁清\"}', '2023-11-02 17:03:40', '2023-11-02 17:03:40');

-- ----------------------------
-- Table structure for breach_record
-- ----------------------------
DROP TABLE IF EXISTS `breach_record`;
CREATE TABLE `breach_record` (
  `id` bigint NOT NULL COMMENT '违约id',
  `serve_provider_id` bigint NOT NULL COMMENT '违约机构或师傅',
  `serve_provider_type` int NOT NULL COMMENT '类型，2：师傅、3：机构',
  `behavior_type` int NOT NULL COMMENT '行为类型，1：待分配时取消，2：待服务时取消，3：服务中取消，4：派单拒绝，5：派单超时',
  `breach_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '违约原因',
  `serve_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务项名称',
  `serve_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务地址',
  `orders_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务编码',
  `served_user_id` bigint NOT NULL COMMENT '被服务人',
  `served_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '被服务人员手机号，脱敏',
  `breach_time` datetime NOT NULL COMMENT '违约时间',
  `breach_day` int NOT NULL COMMENT '违约日，格式例如20200512,2020年5月12日',
  `orders_id` bigint NOT NULL COMMENT '违约单订单id',
  `orders_serve_id` bigint DEFAULT NULL COMMENT '服务单id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='违约记录';

-- ----------------------------
-- Records of breach_record
-- ----------------------------
INSERT INTO `breach_record` VALUES ('1704798076457275392', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-21 18:01:50', '20230921', '2309210000000000038', null);
INSERT INTO `breach_record` VALUES ('1704850841762091008', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-21 21:31:30', '20230921', '2309210000000000042', null);
INSERT INTO `breach_record` VALUES ('1704863326590238720', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-21 22:21:07', '20230921', '2309210000000000042', null);
INSERT INTO `breach_record` VALUES ('1704864015693414400', '1696338624494202882', '2', '2', '看错地址，无法服务', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-21 22:23:51', '20230921', '2309210000000000042', null);
INSERT INTO `breach_record` VALUES ('1706554668584398848', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-26 14:21:54', '20230926', '2309260000000000061', null);
INSERT INTO `breach_record` VALUES ('1706559218703790080', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-26 14:39:59', '20230926', '2309260000000000061', null);
INSERT INTO `breach_record` VALUES ('1706563039525908480', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-09-26 14:55:10', '20230926', '2309260000000000061', null);
INSERT INTO `breach_record` VALUES ('1714261707968258048', '1696338624494202882', '2', '2', '服务地址有误', '日常保洁', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', null, '1701074772546342912', '13333333333', '2023-10-17 20:46:55', '20231017', '2310170000000000001', null);

-- ----------------------------
-- Table structure for history_orders_serve_sync
-- ----------------------------
DROP TABLE IF EXISTS `history_orders_serve_sync`;
CREATE TABLE `history_orders_serve_sync` (
  `id` bigint NOT NULL COMMENT '服务单id，和',
  `serve_provider_id` bigint DEFAULT NULL COMMENT '服务人员或服务机构id',
  `serve_provider_type` int DEFAULT NULL COMMENT '服务者类型，2：服务端服务，3：机构端服务',
  `institution_staff_id` bigint DEFAULT NULL COMMENT '机构服务人员id',
  `institution_staff_name` varchar(50) DEFAULT NULL COMMENT '机构服务人员名称',
  `institution_name` varchar(100) DEFAULT NULL COMMENT '机构名称',
  `orders_origin_type` int DEFAULT NULL COMMENT '订单来源类型，1：抢单，2：派单',
  `contacts_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '客户姓名',
  `contacts_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '客户电话',
  `serve_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务地址',
  `city_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '城市编码',
  `serve_type_id` bigint DEFAULT NULL COMMENT '服务分类id',
  `serve_type_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务分裂名称',
  `serve_start_time` datetime DEFAULT NULL COMMENT '预约时间',
  `serve_item_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务项名称',
  `serve_item_id` bigint DEFAULT NULL COMMENT '服务项id',
  `serve_item_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务图片',
  `serve_status` int DEFAULT NULL COMMENT '服务单状态，3：服务完成，4：订单关闭',
  `serve_provider_staff_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务人姓名',
  `serve_provider_staff_phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务人手机号',
  `canceler_name` varchar(50) DEFAULT NULL COMMENT '取消人姓名',
  `cancel_time` datetime DEFAULT NULL COMMENT '退款时间',
  `cancel_reason` varchar(50) DEFAULT NULL COMMENT '退款原因',
  `real_serve_start_time` datetime DEFAULT NULL COMMENT '实际服务开始时间',
  `real_serve_end_time` datetime DEFAULT NULL COMMENT '实际服务完结时间',
  `serve_before_imgs` json DEFAULT NULL COMMENT '服务前照片',
  `serve_after_imgs` json DEFAULT NULL COMMENT '服务后照片',
  `serve_before_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务前说明',
  `serve_after_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务后说明',
  `orders_amount` decimal(10,2) DEFAULT NULL COMMENT '订单金额',
  `pur_num` int DEFAULT NULL COMMENT '购买数量',
  `serve_num` int DEFAULT NULL COMMENT '服务数量',
  `unit` int DEFAULT NULL COMMENT '单位',
  `display` int DEFAULT '1' COMMENT '服务端/机构端是否展示，1：展示，0：隐藏',
  `is_deleted` int DEFAULT '0' COMMENT '是否是逻辑删除',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `sort_time` datetime DEFAULT NULL COMMENT '排序时间，服务单状态为服务完成，该字段是完成时间；服务单状态为订单关闭，该时间为退款时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `list_query_index` (`serve_provider_id`,`sort_time`,`serve_status`,`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='服务单';

-- ----------------------------
-- Records of history_orders_serve_sync
-- ----------------------------
INSERT INTO `history_orders_serve_sync` VALUES ('2309210000000000036', '1696706462195150849', '3', null, null, '机构03', '2', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-21 22:00:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '0', null, null, '萧炎', '2023-09-23 17:30:51', '测试取消订单', null, null, null, null, null, null, '0.10', null, '1', '1', '1', '0', '1674350264389750786', '2023-10-08 17:30:51', '2023-09-21 08:57:04');
INSERT INTO `history_orders_serve_sync` VALUES ('2309210000000000037', '1696338624494202882', '2', null, null, null, '1', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-21 22:00:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '3', '服务人员02', '15066699132', null, null, null, '2023-09-21 17:38:41', '2023-09-21 17:39:01', '[]', '[]', '非常不错', 'FDFDS', '0.10', null, null, '1', '1', '0', '1701074772546342912', '2023-10-08 15:36:31', '2023-09-21 09:39:52');
INSERT INTO `history_orders_serve_sync` VALUES ('2309210000000000039', '1696338624494202882', '2', null, null, null, '2', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-21 23:30:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '3', '服务人员02', '15066699132', null, null, null, '2023-09-21 17:57:54', '2023-09-21 21:02:26', '[]', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/9252302f-f3b5-498e-af48-c906f80e8e30.png\"]', '霏霏', 'ffff', '0.10', null, null, '1', '1', '0', '1701074772546342912', '2023-10-07 21:34:58', '2023-09-21 13:03:18');
INSERT INTO `history_orders_serve_sync` VALUES ('2309210000000000041', '1696338624494202882', '2', null, null, null, '2', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-21 23:30:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '服务人员02', '15066699132', null, null, null, null, null, null, null, null, null, '0.10', null, null, '1', '1', '0', '1674350264389750786', '2023-10-07 11:05:04', '2023-09-21 13:30:55');
INSERT INTO `history_orders_serve_sync` VALUES ('2309210000000000042', '1696338624494202882', '2', null, null, null, '1', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-22 06:30:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '3', '服务人员02', '15066699132', null, null, null, '2023-09-21 22:24:48', '2023-09-22 10:28:11', '[]', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/f8bb5160-b79e-4f4b-b0f3-3af515f0e026.png\"]', 'fds', 'aaaaaa', '0.10', null, null, '1', '1', '0', '1701074772546342912', '2023-10-07 21:20:08', '2023-09-22 02:29:04');
INSERT INTO `history_orders_serve_sync` VALUES ('2309230000000000043', '1696338624494202882', '2', null, null, null, '1', '吕女士', '13333333333', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '010', '1678649931106705409', '保洁清', '2023-09-23 22:00:00', '日常保洁', '1685894105234755585', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '3', '服务人员02', '15066699132', null, null, null, '2023-09-23 16:31:23', '2023-09-23 16:31:40', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/c9641658-6d1f-418b-90d0-7913361cd7b3.jpg\"]', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/8c46569e-e150-46fc-833d-cfb45d4ed501.jpg\"]', '完成的非常不错', '完成的非常不错11111', '0.10', null, '1', '1', '1', '0', '1701074772546342912', '2023-10-11 10:51:20', '2023-09-23 08:32:31');

-- ----------------------------
-- Table structure for history_orders_sync
-- ----------------------------
DROP TABLE IF EXISTS `history_orders_sync`;
CREATE TABLE `history_orders_sync` (
  `id` bigint NOT NULL COMMENT '订单id',
  `user_id` bigint NOT NULL COMMENT '订单所属人',
  `serve_type_id` bigint DEFAULT NULL COMMENT '服务类型id',
  `serve_provider_id` bigint DEFAULT NULL COMMENT '服务人',
  `serve_provider_type` int DEFAULT NULL COMMENT '服务人类型，2：服务人员，3：机构',
  `serve_item_id` bigint NOT NULL COMMENT '服务项id',
  `serve_id` bigint NOT NULL COMMENT '服务id',
  `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '城市编码',
  `serve_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务类型名称',
  `serve_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务项名称',
  `serve_item_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务项图片',
  `unit` int DEFAULT NULL COMMENT '服务单位',
  `orders_status` int NOT NULL COMMENT '订单状态，500：订单完成，600：已取消，700：已关闭',
  `pay_status` int DEFAULT NULL COMMENT '支付状态，1：支付成功，2：已关闭',
  `refund_status` int DEFAULT NULL COMMENT '退款状态',
  `trade_finish_time` datetime DEFAULT NULL COMMENT '订单完成时间',
  `trading_channel` varchar(255) DEFAULT NULL COMMENT '支付渠道，ALI_PAY：支付宝，WECHAT_PAY：微信',
  `third_order_id` varchar(50) DEFAULT NULL COMMENT '支付流水',
  `dispatch_time` datetime DEFAULT NULL COMMENT '派单时间',
  `price` decimal(10,2) NOT NULL COMMENT '单价',
  `pur_num` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `real_pay_amount` decimal(10,2) NOT NULL COMMENT '实际支付金额',
  `third_refund_order_id` varchar(50) DEFAULT NULL COMMENT '退款流水',
  `canceler_name` varchar(50) DEFAULT NULL COMMENT '取消人姓名',
  `discount_amount` decimal(10,2) NOT NULL COMMENT '优惠金额',
  `serve_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务详细地址',
  `contacts_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人手机号',
  `contacts_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人姓名',
  `serve_provider_staff_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务人姓名',
  `serve_provider_staff_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务人手机号',
  `institution_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '机构名称',
  `institution_phone` varchar(20) DEFAULT NULL COMMENT '机构电话',
  `place_order_time` datetime DEFAULT NULL COMMENT '下单时间',
  `serve_start_time` datetime NOT NULL COMMENT '服务开始时间',
  `serve_end_time` datetime DEFAULT NULL COMMENT '服务结束时间',
  `real_serve_start_time` datetime DEFAULT NULL COMMENT '实际服务开始时间',
  `real_serve_end_time` datetime DEFAULT NULL COMMENT '实际服务结束时间',
  `serve_before_imgs` json DEFAULT NULL COMMENT '服务开始图片',
  `serve_before_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务开始说明',
  `serve_after_imgs` json DEFAULT NULL COMMENT '服务完成图片',
  `serve_after_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务完成说明',
  `payment_timeout` datetime DEFAULT NULL COMMENT '支付超时时间，该时间只对待支付有意义',
  `lon` double(10,5) DEFAULT NULL COMMENT '经度',
  `lat` double(10,5) DEFAULT NULL COMMENT '纬度',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消/被退单时间',
  `cancel_reason` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '取消/被退单原因',
  `year` int DEFAULT NULL COMMENT '下单年份,格式：yyyy',
  `month` int DEFAULT NULL COMMENT '下单月份,格式：yyyyMM',
  `day` int DEFAULT NULL COMMENT '下单所在日,格式：yyyyMMdd',
  `hour` int DEFAULT NULL COMMENT '下单所在小时，格式：yyyyMMddHH',
  `sort_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '排序时间字段',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `sync` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='历史订单完成15天后同步到历史订单同步表中，通过canal同步到历史订单库中；1天后删除（删除条件当天数据和历史订单库中的订单数据数量一致）';

-- ----------------------------
-- Records of history_orders_sync
-- ----------------------------
INSERT INTO `history_orders_sync` VALUES ('2309210000000000036', '1701074772546342912', '1678649931106705409', '1696706462195150849', '3', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-23 09:31:43', 'WECHAT_PAY', null, '2023-09-21 08:57:04', '0.10', '1', '0.10', '0.10', null, '萧炎', '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', null, null, '机构03', '15896123123', '2023-09-21 08:57:04', '2023-09-21 22:00:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-21 16:56:13', '2023-09-23 17:30:51', '测试取消订单', '2023', '202309', '20230923', '2023092309', '2023-10-08 17:30:51', '2023-09-21 08:57:04', null);
INSERT INTO `history_orders_sync` VALUES ('2309210000000000037', '1701074772546342912', '1678649931106705409', '1696338624494202882', '2', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '500', '4', null, '2023-09-23 07:37:19', 'WECHAT_PAY', null, '2023-09-21 08:58:15', '0.10', '1', '0.10', '0.10', null, null, '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', '服务人员02', '15066699132', null, null, '2023-09-21 08:58:15', '2023-09-21 22:00:00', null, '2023-09-21 17:38:41', '2023-09-21 17:39:01', '[]', '非常不错', '[]', 'FDFDS', null, '116.34395', '40.06115', '2023-09-21 16:57:23', null, null, '2023', '202309', '20230921', '2023092108', '2023-10-08 15:36:30', '2023-09-21 09:39:52', null);
INSERT INTO `history_orders_sync` VALUES ('2309210000000000039', '1701074772546342912', '1678649931106705409', '1696338624494202882', '2', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '500', '4', null, '2023-09-22 13:35:50', 'WECHAT_PAY', null, '2023-09-21 09:49:32', '0.10', '1', '0.10', '0.10', null, null, '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', '服务人员02', '15066699132', null, null, '2023-09-21 09:49:32', '2023-09-21 23:30:00', null, '2023-09-21 17:57:54', '2023-09-21 21:02:26', '[]', '霏霏', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/9252302f-f3b5-498e-af48-c906f80e8e30.png\"]', 'ffff', null, '116.34395', '40.06115', '2023-09-21 17:48:41', null, null, '2023', '202309', '20230921', '2023092109', '2023-10-07 21:34:58', '2023-09-21 13:03:18', null);
INSERT INTO `history_orders_sync` VALUES ('2309210000000000041', '1701074772546342912', '1678649931106705409', '1696338624494202882', '2', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-22 03:05:56', 'WECHAT_PAY', null, '2023-09-21 09:57:53', '0.10', '1', '0.10', '0.10', null, null, '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', '服务人员02', '15066699132', null, null, '2023-09-21 09:57:48', '2023-09-21 23:30:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-21 17:57:01', null, null, '2023', '202309', '20230921', '2023092109', '2023-10-07 11:05:04', '2023-09-21 13:30:55', null);
INSERT INTO `history_orders_sync` VALUES ('2309210000000000042', '1701074772546342912', '1678649931106705409', '1696338624494202882', '2', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '500', '4', null, '2023-09-22 13:21:00', 'WECHAT_PAY', null, '2023-09-21 14:24:42', '0.10', '1', '0.10', '0.10', null, null, '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', '服务人员02', '15066699132', null, null, '2023-09-21 13:00:09', '2023-09-22 06:30:00', null, '2023-09-21 22:24:48', '2023-09-22 10:28:11', '[]', 'fds', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/f8bb5160-b79e-4f4b-b0f3-3af515f0e026.png\"]', 'aaaaaa', null, '116.34395', '40.06115', '2023-09-21 20:59:17', null, null, '2023', '202309', '20230921', '2023092113', '2023-10-07 21:20:08', '2023-09-22 02:29:04', null);
INSERT INTO `history_orders_sync` VALUES ('2309230000000000043', '1701074772546342912', '1678649931106705409', '1696338624494202882', '2', '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '500', '4', null, '2023-09-26 02:52:08', 'WECHAT_PAY', null, '2023-09-23 08:19:13', '0.10', '1', '0.10', '0.10', null, null, '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', '服务人员02', '15066699132', null, null, '2023-09-23 08:19:08', '2023-09-23 22:00:00', null, '2023-09-23 16:31:23', '2023-09-23 16:31:40', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/c9641658-6d1f-418b-90d0-7913361cd7b3.jpg\"]', '完成的非常不错', '[\"https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/8c46569e-e150-46fc-833d-cfb45d4ed501.jpg\"]', '完成的非常不错11111', null, '116.34395', '40.06115', '2023-09-23 16:18:20', null, null, '2023', '202309', '20230926', '2023092602', '2023-10-11 10:51:19', '2023-09-23 08:32:31', null);
INSERT INTO `history_orders_sync` VALUES ('2309250000000000057', '1701074772546342912', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-26 05:38:06', 'WECHAT_PAY', null, null, '0.10', '1', '0.10', '0.10', null, '微信用户', '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', null, null, null, null, '2023-09-25 06:14:39', '2023-09-25 17:00:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-25 14:13:48', '2023-09-26 13:37:14', '下单地址有误', '2023', '202309', '20230926', '2023092605', '2023-10-11 13:37:14', '2023-09-26 05:38:06', null);
INSERT INTO `history_orders_sync` VALUES ('2309250000000000060', '1701074772546342912', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-26 05:37:52', 'WECHAT_PAY', null, null, '0.10', '1', '0.10', '0.10', null, '微信用户', '0.00', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', null, null, null, null, '2023-09-25 06:34:18', '2023-09-25 17:00:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-25 14:33:29', '2023-09-26 13:37:01', '下单地址有误', '2023', '202309', '20230926', '2023092605', '2023-10-11 13:37:01', '2023-09-26 05:37:52', null);
INSERT INTO `history_orders_sync` VALUES ('2309260000000000062', '1701074772546342912', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-26 07:35:59', 'WECHAT_PAY', null, null, '1.00', '1', '1.00', '0.50', null, '微信用户', '0.50', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', null, null, null, null, '2023-09-26 07:35:33', '2023-09-27 08:00:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-26 15:34:41', '2023-09-26 15:35:07', '问题已解决，不需要了', '2023', '202309', '20230926', '2023092607', '2023-10-11 15:35:07', '2023-09-26 07:35:59', null);
INSERT INTO `history_orders_sync` VALUES ('2309260000000000063', '1701074772546342912', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '1', '2023-09-26 07:46:12', 'WECHAT_PAY', null, null, '1.00', '1', '1.00', '0.80', null, '微信用户', '0.20', '北京市北京市昌平区北京市昌平区回龙观街道金燕龙科研楼', '13333333333', '吕女士', null, null, null, null, '2023-09-26 07:44:54', '2023-09-27 09:00:00', null, null, null, null, null, null, null, null, '116.34395', '40.06115', '2023-09-26 15:44:02', '2023-09-26 15:45:20', '下单地址有误', '2023', '202309', '20230926', '2023092607', '2023-10-11 15:45:20', '2023-09-26 07:46:12', null);
INSERT INTO `history_orders_sync` VALUES ('2310280000000000004', '1716346406098296832', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '2', '2023-10-28 09:40:35', 'WECHAT_PAY', null, null, '1.00', '1', '1.00', '1.00', null, '普通用户72135', '0.00', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', null, null, null, null, '2023-10-28 08:52:01', '2023-10-29 10:00:00', null, null, null, null, null, null, null, null, '113.83892', '34.57203', '2023-10-28 17:03:25', '2023-10-28 17:04:06', '问题已解决，不需要了', '2023', '202310', '20231028', '2023102809', '2023-11-12 17:39:47', '2023-10-28 09:40:35', null);
INSERT INTO `history_orders_sync` VALUES ('2310280000000000005', '1716346406098296832', '1678649931106705409', null, null, '1685894105234755585', '1693815624114970626', '010', '保洁清', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '700', '4', '2', '2023-10-28 13:53:51', 'WECHAT_PAY', null, null, '1.00', '1', '1.00', '1.00', null, '普通用户72135', '0.00', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', null, null, null, null, '2023-10-28 13:52:37', '2023-10-29 13:30:00', null, null, null, null, null, null, null, null, '113.83892', '34.57203', '2023-10-28 21:52:17', '2023-10-28 21:52:33', '问题已解决，不需要了', '2023', '202310', '20231028', '2023102813', '2023-11-12 21:52:59', '2023-10-28 13:53:51', null);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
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
  `orders_status` int NOT NULL COMMENT '订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：已取消，700：已关闭',
  `pay_status` int DEFAULT NULL COMMENT '支付状态，2：待支付，4：支付成功',
  `refund_status` int DEFAULT NULL COMMENT '退款状态 1退款中 2退款成功 3退款失败',
  `price` decimal(10,2) NOT NULL COMMENT '单价',
  `pur_num` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `real_pay_amount` decimal(10,2) NOT NULL COMMENT '实际支付金额',
  `discount_amount` decimal(10,2) NOT NULL COMMENT '优惠金额',
  `coupon_id` bigint DEFAULT NULL COMMENT '使用的优惠券id（GAP-SET-001 订单侧券快照）',
  `pass_id` bigint DEFAULT NULL COMMENT '使用的次卡id（MK-CARD-001 订单侧快照）',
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
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='订单表';

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES ('2310290000000000006', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698627600006', null, '2023-10-29 11:45:56', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2310290000000000007', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698607800007', null, '2023-10-29 12:45:36', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2310290000000000008', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698607800008', null, '2023-10-29 12:47:35', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2310300000000000011', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '100', '4', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', '2023-10-30 21:25:35', null, '0', '1718981758290255874', '4200001988202310308551503916', null, null, 'WECHAT_PAY', '1', '1698710400011', null, '2023-10-30 13:23:25', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2310300000000000012', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', '1718983196756172802', null, null, null, 'ALI_PAY', '1', '1698696000012', null, '2023-10-30 13:29:12', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2310310000000000011', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '100', '4', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', '2023-10-31 17:00:53', null, '0', '1719276609644908545', '4200001971202310316899459013', null, null, 'WECHAT_PAY', '1', '1698796800011', null, '2023-10-31 08:49:18', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000012', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '600', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698912000012', null, '2023-11-01 06:53:00', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000013', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '600', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698944400013', null, '2023-11-01 13:24:53', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000014', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '600', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1698946200014', null, '2023-11-01 13:30:19', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000015', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '700', '4', '2', '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', '2023-11-01 21:54:16', null, '0', '1719712050370170881', '4200001991202311013890714230', '1719715740460109825', '50301507672023110132905200019', 'WECHAT_PAY', '1', '1698948000015', null, '2023-11-01 13:45:28', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000016', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', '1719716830744268802', null, null, null, 'WECHAT_PAY', '1', '1699030800016', null, '2023-11-01 14:03:51', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000017', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', '1719717271708225538', null, null, null, 'WECHAT_PAY', '1', '1698951600017', null, '2023-11-01 14:06:15', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000018', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', '1719717777692282881', null, null, null, 'WECHAT_PAY', '1', '1698859800018', null, '2023-11-01 14:08:16', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311010000000000019', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '0', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', null, null, null, null, null, '1', '1699029000019', null, '2023-11-01 14:10:41', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311020000000000018', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '600', '2', null, '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', null, null, '0', '1719888545902235649', null, null, null, 'WECHAT_PAY', '1', '1699124400018', null, '2023-11-02 09:23:22', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311020000000000019', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '700', '4', '2', '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', '2023-11-02 10:04:05', null, '0', '1719898040573366274', '4200001982202311024760791736', '1719898405972742146', '50301307412023110220863640032', 'WECHAT_PAY', '1', '1698951600019', null, '2023-11-02 10:04:30', '2024-08-19 14:06:05');
INSERT INTO `orders` VALUES ('2311020000000000020', '1716346406098296832', '1678649931106705409', '保洁清', '1685894105234755585', '日常保洁', 'https://yjy-xzbjzfw-oss.oss-cn-hangzhou.aliyuncs.com/aa6489e5-cd92-42f0-837a-952c99653b8b.png', '1', '1693815624114970626', '700', '4', '2', '1.00', '1', '1.00', '1.00', '0.00', '010', '河南省郑州市金水区花园路农业路口', '13333333333', '苗先生', '2024-08-19 09:00:00', '113.83892', '34.57203', '2023-11-02 17:02:46', null, '0', '1720003382166687746', '4200001993202311024603167035', '1720003611095994370', '50310107672023110203717204611', 'WECHAT_PAY', '1', '1698942600020', null, '2023-11-02 17:01:33', '2024-08-19 14:06:05');

-- ----------------------------
-- Table structure for orders_canceled
-- ----------------------------
DROP TABLE IF EXISTS `orders_canceled`;
CREATE TABLE `orders_canceled` (
  `id` bigint NOT NULL COMMENT '订单id',
  `canceller_id` bigint DEFAULT NULL COMMENT '取消人',
  `canceler_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '取消人名称',
  `canceller_type` int DEFAULT NULL COMMENT '取消人类型，1：普通用户，4：运营人员',
  `cancel_reason` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '取消原因',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='订单取消表';

-- ----------------------------
-- Records of orders_canceled
-- ----------------------------
INSERT INTO `orders_canceled` VALUES ('2309180000000000018', '1701074772546342912', '微信用户', '1', '问题已解决，不需要了', '2023-09-20 16:33:51', '2023-09-20 08:34:42', '2023-09-20 08:34:42');
INSERT INTO `orders_canceled` VALUES ('2309190000000000032', '1701074772546342912', '微信用户', '1', '问题已解决，不需要了', '2023-09-20 16:21:51', '2023-09-20 08:22:43', '2023-09-20 08:22:43');
INSERT INTO `orders_canceled` VALUES ('2309210000000000036', '1674350264389750786', '萧炎', '4', '测试取消订单', '2023-09-23 17:30:51', '2023-09-23 09:31:43', '2023-09-23 09:31:43');
INSERT INTO `orders_canceled` VALUES ('2309210000000000041', '1674350264389750786', '萧炎', '4', 'aaaaaaaaaaaa', '2023-09-22 11:05:04', '2023-09-22 03:05:56', '2023-09-22 03:05:56');
INSERT INTO `orders_canceled` VALUES ('2309250000000000057', '1701074772546342912', '微信用户', '1', '下单地址有误', '2023-09-26 13:37:14', '2023-09-26 05:38:06', '2023-09-26 05:38:06');
INSERT INTO `orders_canceled` VALUES ('2309250000000000060', '1701074772546342912', '微信用户', '1', '下单地址有误', '2023-09-26 13:37:01', '2023-09-26 05:37:52', '2023-09-26 05:37:52');
INSERT INTO `orders_canceled` VALUES ('2309260000000000062', '1701074772546342912', '微信用户', '1', '问题已解决，不需要了', '2023-09-26 15:35:07', '2023-09-26 07:35:59', '2023-09-26 07:35:59');
INSERT INTO `orders_canceled` VALUES ('2309260000000000063', '1701074772546342912', '微信用户', '1', '下单地址有误', '2023-09-26 15:45:20', '2023-09-26 07:46:12', '2023-09-26 07:46:12');
INSERT INTO `orders_canceled` VALUES ('2310280000000000004', '1716346406098296832', '普通用户72135', '1', '问题已解决，不需要了', '2023-10-28 17:04:06', '2023-10-28 09:04:57', '2023-10-28 09:04:57');
INSERT INTO `orders_canceled` VALUES ('2310280000000000005', '1716346406098296832', '普通用户72135', '1', '问题已解决，不需要了', '2023-10-28 21:52:33', '2023-10-28 13:53:25', '2023-10-28 13:53:25');
INSERT INTO `orders_canceled` VALUES ('2311010000000000012', null, null, null, '问题已解决，不需要了', null, '2023-11-01 13:13:07', '2023-11-01 13:13:07');
INSERT INTO `orders_canceled` VALUES ('2311010000000000013', null, null, null, '下单地址有误', null, '2023-11-01 13:25:09', '2023-11-01 13:25:09');
INSERT INTO `orders_canceled` VALUES ('2311010000000000014', '1716346406098296832', '普通用户72135', '1', '下单时间错误', '2023-11-01 21:29:39', '2023-11-01 13:30:35', '2023-11-01 13:30:35');
INSERT INTO `orders_canceled` VALUES ('2311010000000000015', '1716346406098296832', '普通用户72135', '1', '商家联系不上', '2023-11-01 21:59:18', '2023-11-01 14:00:13', '2023-11-01 14:00:13');
INSERT INTO `orders_canceled` VALUES ('2311020000000000018', '1716346406098296832', '普通用户72135', '1', '下单时间错误', '2023-11-02 10:02:01', '2023-11-02 10:02:52', '2023-11-02 10:02:52');
INSERT INTO `orders_canceled` VALUES ('2311020000000000019', '1716346406098296832', '普通用户72135', '1', '下单时间错误', '2023-11-02 10:05:09', '2023-11-02 10:06:00', '2023-11-02 10:06:00');
INSERT INTO `orders_canceled` VALUES ('2311020000000000020', '1716346406098296832', '普通用户72135', '1', '下单时间错误', '2023-11-02 17:03:12', '2023-11-02 17:04:06', '2023-11-02 17:04:06');

-- ----------------------------
-- Table structure for orders_dispatch
-- ----------------------------
DROP TABLE IF EXISTS `orders_dispatch`;
CREATE TABLE `orders_dispatch` (
  `id` bigint NOT NULL COMMENT '订单id',
  `orders_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '订单id',
  `city_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '城市编码',
  `serve_type_id` bigint DEFAULT NULL COMMENT '服务分类id',
  `serve_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务名称',
  `serve_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务分类名称',
  `serve_item_id` bigint DEFAULT NULL COMMENT '服务项id',
  `serve_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务地址',
  `serve_item_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务项目图片',
  `orders_amount` decimal(10,2) DEFAULT NULL COMMENT '订单金额',
  `serve_start_time` datetime NOT NULL COMMENT '服务开始时间',
  `lon` double(10,5) DEFAULT NULL COMMENT '经度',
  `lat` double(10,5) DEFAULT NULL COMMENT '纬度',
  `pur_num` int NOT NULL COMMENT '服务数量',
  `is_transfer_manual` int DEFAULT '0' COMMENT '是否转人工',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='派单池';

-- ----------------------------
-- Records of orders_dispatch
-- ----------------------------

-- ----------------------------
-- Table structure for orders_refund
-- ----------------------------
DROP TABLE IF EXISTS `orders_refund`;
CREATE TABLE `orders_refund` (
  `id` bigint NOT NULL COMMENT '订单id',
  `trading_order_no` bigint DEFAULT NULL COMMENT '支付服务交易单号',
  `real_pay_amount` decimal(10,2) DEFAULT NULL COMMENT '实付金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单退款表';

-- ----------------------------
-- Records of orders_refund
-- ----------------------------

-- ----------------------------
-- Table structure for orders_seize
-- ----------------------------
DROP TABLE IF EXISTS `orders_seize`;
CREATE TABLE `orders_seize` (
  `id` bigint NOT NULL COMMENT '订单id',
  `city_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '城市编码',
  `serve_type_id` bigint DEFAULT NULL COMMENT '服务分类id',
  `serve_item_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务名称',
  `serve_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务分类名称',
  `serve_item_id` bigint DEFAULT NULL COMMENT '服务项id',
  `serve_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务地址',
  `serve_item_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务项目图片',
  `orders_amount` decimal(10,2) DEFAULT NULL COMMENT '订单总金额',
  `serve_start_time` datetime NOT NULL COMMENT '服务开始时间',
  `pay_success_time` datetime DEFAULT NULL COMMENT '订单支付成功时间，用于计算是否进入派单',
  `lon` double(10,5) DEFAULT NULL COMMENT '经度',
  `lat` double(10,5) DEFAULT NULL COMMENT '纬度',
  `pur_num` int NOT NULL COMMENT '服务数量',
  `is_time_out` int DEFAULT '0' COMMENT '抢单是否超时',
  `sort_by` bigint DEFAULT NULL COMMENT '抢单列表排序字段',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `sort_by_index` (`sort_by`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='抢单池';

-- ----------------------------
-- Records of orders_seize
-- ----------------------------
INSERT INTO `orders_seize` VALUES ('1', '11', '11', '2024-8-19 09:00:00', '2024-8-19 09:00:00', null, '2024-8-19 09:00:00', '2024-8-19 09:00:00', null, '2024-08-19 09:00:00', null, null, null, '2222', '0', null, '2024-08-19 14:08:13', '2024-08-19 14:08:13');

-- ----------------------------
-- Table structure for orders_serve
-- ----------------------------
DROP TABLE IF EXISTS `orders_serve`;
CREATE TABLE `orders_serve` (
  `id` bigint NOT NULL COMMENT '任务id',
  `user_id` bigint DEFAULT NULL COMMENT '属于哪个用户',
  `serve_provider_id` bigint NOT NULL COMMENT '服务人员或服务机构id',
  `serve_provider_type` int DEFAULT NULL COMMENT '服务者类型，2：服务端服务，3：机构端服务',
  `institution_staff_id` bigint DEFAULT NULL COMMENT '机构服务人员id',
  `orders_id` bigint NOT NULL COMMENT '订单id',
  `orders_origin_type` int NOT NULL COMMENT '订单来源类型，1：抢单，2：派单',
  `city_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '城市编码',
  `serve_type_id` bigint NOT NULL COMMENT '服务分类id',
  `serve_start_time` datetime DEFAULT NULL COMMENT '预约时间',
  `serve_item_id` bigint NOT NULL COMMENT '服务项id',
  `serve_status` int NOT NULL COMMENT '任务状态',
  `settlement_status` int NOT NULL DEFAULT '0' COMMENT '结算状态，0：不可结算，1：待结算，2：结算完成',
  `real_serve_start_time` datetime DEFAULT NULL COMMENT '实际服务开始时间',
  `real_serve_end_time` datetime DEFAULT NULL COMMENT '实际服务完结时间',
  `serve_before_imgs` json DEFAULT NULL COMMENT '服务前照片',
  `serve_after_imgs` json DEFAULT NULL COMMENT '服务后照片',
  `serve_item_img` varchar(255) DEFAULT NULL,
  `serve_before_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务前说明',
  `serve_after_illustrate` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '服务后说明',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间,可以是退单，可以是取消时间',
  `orders_amount` decimal(10,2) DEFAULT NULL COMMENT '订单金额',
  `pur_num` int DEFAULT NULL COMMENT '购买数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `sort_by` bigint DEFAULT NULL COMMENT '排序字段（serve_start_time（秒级时间戳）+订单id（后6位））',
  `display` int DEFAULT '1' COMMENT '服务端/机构端是否展示，1：展示，0：隐藏',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `is_newbie_order` int NOT NULL DEFAULT 0 COMMENT '是否新手单：1是（前N单100%抽检），0否（S4-B4）',
  `newbie_extend_count` int NOT NULL DEFAULT 0 COMMENT '新手期延长单数（差评/抽检驳回转复核后延长，S4-B4）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='服务单表';

-- ----------------------------
-- Records of orders_serve
-- ----------------------------

-- ----------------------------
-- Table structure for serve_provider_sync
-- ----------------------------
DROP TABLE IF EXISTS `serve_provider_sync`;
CREATE TABLE `serve_provider_sync` (
  `id` bigint NOT NULL,
  `serve_times` json DEFAULT NULL COMMENT '服务时间段',
  `acceptance_num` int DEFAULT NULL COMMENT '接单数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='服务状态表';

-- ----------------------------
-- Records of serve_provider_sync
-- ----------------------------
INSERT INTO `serve_provider_sync` VALUES ('1696338624494202882', '[2023101723, 2023101722]', '2');
INSERT INTO `serve_provider_sync` VALUES ('1696706462195150849', '[]', '2');

-- ----------------------------
-- Table structure for state_persister
-- ----------------------------
DROP TABLE IF EXISTS `state_persister`;
CREATE TABLE `state_persister` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `state_machine_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '状态机名称',
  `biz_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '业务id',
  `state` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `唯一索引` (`state_machine_name`,`biz_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1720002969933725699 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='状态机持久化表';

-- ----------------------------
-- Records of state_persister
-- ----------------------------
INSERT INTO `state_persister` VALUES ('1703597113423974402', 'order', '2309180000000000017', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1703614442400677890', 'order', '2309180000000000018', 'CANCELED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1703614852641415169', 'order', '2309180000000000019', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1703717277117251586', 'order', '2309180000000000020', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704036781277843457', 'order', '2309190000000000021', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704037259042623490', 'order', '2309190000000000022', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704037987173797889', 'order', '2309190000000000023', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704038886696816642', 'order', '2309190000000000024', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704039201630326785', 'order', '2309190000000000025', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704039671891574786', 'order', '2309190000000000026', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704041100601462786', 'order', '2309190000000000027', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704064867142795265', 'order', '2309190000000000028', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704065848488341505', 'order', '2309190000000000029', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704066275527208961', 'order', '2309190000000000030', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704067124496281601', 'order', '2309190000000000031', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704069905735024641', 'order', '2309190000000000032', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704413690130087937', 'order', '2309200000000000033', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704764690116395009', 'order', '2309210000000000034', 'NO_SERVE', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704780558942617602', 'order', '2309210000000000035', 'NO_SERVE', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704781563553923073', 'order', '2309210000000000036', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704781858841313281', 'order', '2309210000000000037', 'FINISHED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704794391111397377', 'order', '2309210000000000038', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704794766241558529', 'order', '2309210000000000039', 'FINISHED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704796846855385089', 'order', '2309210000000000041', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1704842734885761026', 'order', '2309210000000000042', 'FINISHED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1705496792029986818', 'order', '2309230000000000043', 'FINISHED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1705852641625882625', 'order', 'test101', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1705854124530462721', 'order', '101', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1705863029281112066', 'order', '102', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706149491759235074', 'order', '2309250000000000044', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706184714437795841', 'order', '2309250000000000051', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706190087186030594', 'order', '2309250000000000056', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706190243935559681', 'order', '2309250000000000057', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706195187010920449', 'order', '2309250000000000060', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706554508697784321', 'order', '2309260000000000061', 'NO_EVALUATION', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706572987001786370', 'order', '2309260000000000062', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706575339490430978', 'order', '2309260000000000063', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1706575748061777922', 'order', '2309260000000000064', 'NO_EVALUATION', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1714219032242339841', 'order', '2310170000000000001', 'NO_SERVE', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1714256780227559426', 'order', '2310170000000000002', 'NO_EVALUATION', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1714264289302593537', 'order', '2310170000000000003', 'NO_SERVE', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1718188647226114050', 'order', '2310280000000000004', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1718264289591660545', 'order', '2310280000000000005', 'CLOSED', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719546857350496258', 'order', '103', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719556737713164289', 'order', '104', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719608226116538369', 'order', '2311010000000000012', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719706845020692482', 'order', '2311010000000000013', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719708214578499585', 'order', '2311010000000000014', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719712026588356610', 'order', '2311010000000000015', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719716652444295170', 'order', '2311010000000000016', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719717256277270530', 'order', '2311010000000000017', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719717761518936065', 'order', '2311010000000000018', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719718371072942082', 'order', '2311010000000000019', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719887677958148098', 'order', '2311020000000000018', 'NO_PAY', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1719898030544801794', 'order', '2311020000000000019', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
INSERT INTO `state_persister` VALUES ('1720002969933725698', 'order', '2311020000000000020', 'DISPATCHING', '2024-08-19 09:00:00', '2024-08-19 14:06:50');
-- ----------------------------
-- 售后工单（需求文档 26 §2.2；orders 三库广播表，三库各一份）
-- 唯一键 (orders_id, type, open_flag)：未结案时 open_flag=1，结案后写本行 id，保证同单同类型同时只有一张未结案工单
-- ----------------------------
DROP TABLE IF EXISTS `after_sale_ticket`;
CREATE TABLE `after_sale_ticket` (
  `id` bigint NOT NULL COMMENT '工单id',
  `ticket_no` varchar(32) NOT NULL COMMENT '工单号 AS+yyyyMMdd+6位序列',
  `orders_id` bigint NOT NULL COMMENT '订单id',
  `orders_serve_id` bigint DEFAULT NULL COMMENT '服务单id',
  `orders_code` varchar(50) DEFAULT NULL COMMENT '订单业务编码',
  `user_id` bigint NOT NULL COMMENT '下单用户id',
  `serve_provider_id` bigint DEFAULT NULL COMMENT '服务者/机构id',
  `serve_provider_type` int DEFAULT NULL COMMENT '2师傅 3机构',
  `city_code` varchar(12) DEFAULT NULL COMMENT '城市编码，运营分派用',
  `source` int NOT NULL COMMENT '来源，1客户 2服务者 3运营 4系统',
  `type` int NOT NULL COMMENT '类型，1物品损坏 2服务加项争议 3质量投诉 4超时 5爽约 6其他',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态，0待受理 1处理中 2待客户补充 3已解决 4已关闭',
  `priority` int NOT NULL DEFAULT '0' COMMENT '优先级，0普通 1紧急 2重大',
  `title` varchar(100) NOT NULL COMMENT '工单标题',
  `content` varchar(1000) NOT NULL COMMENT '发起方描述（含后续补充，截断1000字）',
  `image_urls` varchar(2000) DEFAULT NULL COMMENT '凭证图，JSON 数组存对象存储URL，禁止存 base64',
  `expect_type` int DEFAULT NULL COMMENT '期望处理，1重做 2退款 3补偿 4仅反馈',
  `handler_id` bigint DEFAULT NULL COMMENT '受理人id',
  `handler_name` varchar(50) DEFAULT NULL COMMENT '受理人姓名',
  `handler_note` varchar(1000) DEFAULT NULL COMMENT '受理人最新回复',
  `first_response_at` datetime DEFAULT NULL COMMENT '首次响应时间，SLA 计算基准',
  `close_result` int DEFAULT NULL COMMENT '结案结论，1重做 2退款 3补偿 4驳回 5无责',
  `compensate_amount` decimal(10,2) DEFAULT NULL COMMENT '补偿金额，退款走 refund_record',
  `refund_no` varchar(64) DEFAULT NULL COMMENT '关联退款单号',
  `insurance_policy_no` varchar(64) DEFAULT NULL COMMENT '走保险结案时的保单号/平台保障单号',
  `related_ticket_id` bigint DEFAULT NULL COMMENT '关联工单（重做后二次投诉）',
  `open_flag` bigint NOT NULL DEFAULT '1' COMMENT '未结案标记：未结案=1，结案后写本行id',
  `closed_at` datetime DEFAULT NULL COMMENT '结案时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_ticket_no` (`ticket_no`) USING BTREE,
  UNIQUE KEY `uk_orders_type_open` (`orders_id`,`type`,`open_flag`) USING BTREE,
  KEY `idx_user_status` (`user_id`,`status`) USING BTREE,
  KEY `idx_handler_status` (`handler_id`,`status`) USING BTREE,
  KEY `idx_city_status` (`city_code`,`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='售后工单';


-- ----------------------------
-- 服务承诺命中记录 promise_record（需求文档 26 §4，orders 广播表）
-- 唯一键 (orders_id, promise_code)：同一订单同一承诺只兑现一次
-- ----------------------------
DROP TABLE IF EXISTS `promise_record`;
CREATE TABLE `promise_record` (
  `id` bigint NOT NULL COMMENT '主键',
  `orders_id` bigint NOT NULL COMMENT '订单id',
  `orders_serve_id` bigint DEFAULT NULL COMMENT '服务单id',
  `promise_code` varchar(16) NOT NULL COMMENT '承诺编码 LATE超时必赔 REDO不满意重做',
  `hit_reason` varchar(500) DEFAULT NULL COMMENT '命中依据，如"预约10:00实到10:22，迟到22分钟"',
  `hit_at` datetime DEFAULT NULL COMMENT '命中时间',
  `appoint_time` datetime DEFAULT NULL COMMENT '预约开始时间',
  `actual_time` datetime DEFAULT NULL COMMENT '实际打卡时间',
  `late_minutes` int DEFAULT NULL COMMENT '迟到分钟',
  `compensate_type` int DEFAULT NULL COMMENT '补偿方式，1券 2退款 3免单 4重做',
  `compensate_value` decimal(10,2) DEFAULT NULL COMMENT '券面额或退款金额',
  `ticket_id` bigint DEFAULT NULL COMMENT '关联工单id',
  `redo_orders_id` bigint DEFAULT NULL COMMENT '重做单id（0元重做订单，REDO专用）',
  `state` int NOT NULL DEFAULT '0' COMMENT '状态，0已判定待发放 1已发放 2发放失败 3客户放弃',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_orders_code` (`orders_id`,`promise_code`) USING BTREE,
  KEY `idx_state_hit` (`state`,`hit_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='服务承诺命中记录';