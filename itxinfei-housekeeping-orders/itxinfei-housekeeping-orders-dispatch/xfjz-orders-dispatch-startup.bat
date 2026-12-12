@echo off
chcp 65001
title itxinfei-housekeeping-orders-dispatch
echo.
echo [信息] 打包派单工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动派单工程。
echo.
java -Dfile.encoding=utf-8 -Xmx256m -jar target/itxinfei-housekeeping-orders-dispatch.jar
