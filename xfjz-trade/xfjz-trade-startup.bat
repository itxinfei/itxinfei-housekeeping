@echo off
chcp 65001
title xfjz-trade
echo.
echo [信息] 打包支付工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动支付工程。
echo.
java -Dfile.encoding=utf-8 -Xmx128m -jar target/xfjz-trade.jar
