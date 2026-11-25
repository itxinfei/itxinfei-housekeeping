-- 心飞家政 · 初始化脚本（MySQL 首次启动时执行）
-- 命名口径：库名 = 项目代号 + 微服务子域（xfjz-orders → xfjz_orders），账号 = 库名
-- 禁止 GRANT ALL ON *.*，一律按库授权
CREATE DATABASE IF NOT EXISTS `xfjz_orders`         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_orders_0`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_orders_1`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_orders_2`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_orders_history` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_trade`          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_customer`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_foundations`    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS `xfjz_market`         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- 服务账号：xfjz / 123456（dev 档），只授本项目的 9 个库
CREATE USER IF NOT EXISTS 'xfjz'@'%' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON `xfjz_orders`.*         TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_orders_0`.*       TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_orders_1`.*       TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_orders_2`.*       TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_orders_history`.* TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_trade`.*          TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_customer`.*       TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_foundations`.*    TO 'xfjz'@'%';
GRANT ALL PRIVILEGES ON `xfjz_market`.*         TO 'xfjz'@'%';
FLUSH PRIVILEGES;

-- Nacos 3.3 standalone 使用内嵌 Derby，不再建 MySQL 配置库（旧 nacos_xinfei 已被配置中心迁移替代）
