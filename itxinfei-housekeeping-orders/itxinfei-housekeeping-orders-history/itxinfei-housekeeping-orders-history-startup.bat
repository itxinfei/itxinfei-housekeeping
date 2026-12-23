@echo off
chcp 65001
title itxinfei-housekeeping-orders-history
echo.
echo [信息] 打包历史订单工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动历史订单工程。
echo.
java -Dfile.encoding=utf-8 -Xmx256m -jar target/itxinfei-housekeeping-orders-history.jar
