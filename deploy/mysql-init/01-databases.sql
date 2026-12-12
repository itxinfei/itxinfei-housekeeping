-- 心飞家政 · 初始化脚本（MySQL 首次启动时执行）
-- 命名口径：库名 = 项目代号 + 微服务子域（xfjz-orders → itxinfei_housekeeping_orders），账号 = 库名
-- 禁止 GRANT ALL ON *.*，一律按库授权
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_orders`         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_orders_0`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_orders_1`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_orders_2`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_orders_history` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_trade`          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_customer`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_foundations`    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `itxinfei_housekeeping_market`         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- 服务账号：xfjz / 123456（dev 档），只授本项目的 9 个库
CREATE USER IF NOT EXISTS 'itxinfei_housekeeping'@'%' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_orders`.*         TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_orders_0`.*       TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_orders_1`.*       TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_orders_2`.*       TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_orders_history`.* TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_trade`.*          TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_customer`.*       TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_foundations`.*    TO 'itxinfei_housekeeping'@'%';
GRANT ALL PRIVILEGES ON `itxinfei_housekeeping_market`.*         TO 'itxinfei_housekeeping'@'%';
FLUSH PRIVILEGES;

-- Nacos 3.3 standalone 使用内嵌 Derby，不再建 MySQL 配置库（旧 nacos_xinfei 已被配置中心迁移替代）