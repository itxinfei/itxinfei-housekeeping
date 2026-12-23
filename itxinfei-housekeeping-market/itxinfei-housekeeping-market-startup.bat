@echo off
chcp 65001
title itxinfei-housekeeping-market
echo.
echo [信息] 打包营销工程。
echo.
call  mvn  package -DskipTests=true
echo.
echo [信息] 启动营销工程。
echo.
java -Dfile.encoding=utf-8 -Xmx256m -jar target/itxinfei-housekeeping-market.jar
