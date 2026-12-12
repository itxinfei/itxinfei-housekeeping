@echo off
chcp 65001
title itxinfei-housekeeping-orders-manager
echo.
echo [信息] 打包订单管理工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动订单管理工程。
echo.
java -Dfile.encoding=utf-8 -Xmx256m -jar target/itxinfei-housekeeping-orders-manager.jar
