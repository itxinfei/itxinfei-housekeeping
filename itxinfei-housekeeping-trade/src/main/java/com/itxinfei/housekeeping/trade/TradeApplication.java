package com.itxinfei.housekeeping.trade;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@MapperScan("com.itxinfei.housekeeping.trade.mapper")
@SpringBootApplication
@EnableScheduling
public class TradeApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(TradeApplication.class)
                .build(args)
                .run(args);
        log.info("上门维修服务-支付服务启动");
    }
}
