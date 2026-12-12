@echo off
chcp 65001
title itxinfei-housekeeping-orders-seize
echo.
echo [信息] 打包抢单工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动抢单工程。
echo.
java -Dfile.encoding=utf-8 -Xmx256m -jar target/itxinfei-housekeeping-orders-seize.jar
