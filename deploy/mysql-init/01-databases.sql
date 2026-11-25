-- 心飞家政 · 初始化脚本（MySQL 首次启动时执行）
-- 业务库（utf8mb4 / utf8mb4_general_ci）
CREATE DATABASE IF NOT EXISTS `xinfei-customer`       DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-foundations`    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-market`         DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-trade`          DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-orders-0`      DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-orders-1`      DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-orders-2`      DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS `xinfei-orders-history` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 服务账号（手册口径：xfjz / 123456，全库权限）
CREATE USER IF NOT EXISTS 'xfjz'@'%' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON *.* TO 'xfjz'@'%';
FLUSH PRIVILEGES;

-- Nacos 配置库
CREATE DATABASE IF NOT EXISTS `nacos_xinfei` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE `nacos_xinfei`;
SOURCE /docker-entrypoint-initdb.d/nacos-schema.sql;
