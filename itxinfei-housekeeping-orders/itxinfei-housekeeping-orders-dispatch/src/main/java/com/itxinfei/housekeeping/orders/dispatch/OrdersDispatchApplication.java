package com.itxinfei.housekeeping.orders.dispatch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/**
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication
@Slf4j
public class OrdersDispatchApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(OrdersDispatchApplication.class)
                .build(args)
                .run(args);
        log.info("上门维修服务-派单微服务启动");
    }
}
