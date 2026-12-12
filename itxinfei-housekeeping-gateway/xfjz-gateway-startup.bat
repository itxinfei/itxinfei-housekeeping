@echo off
chcp 65001
title itxinfei-housekeeping-gateway
echo.
echo [信息] 打包网关工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动网关工程。
echo.
java -Dfile.encoding=utf-8 -Xmx128m -jar target/itxinfei-housekeeping-gateway.jar
