package com.itxinfei.housekeeping.statemachine.config;

import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * 状态机配置
 *
 * @author itxinfei（心飞为你飞）
 **/
@ComponentScan(value = {"com.itxinfei.housekeeping.statemachine"})
public class StateConfiguration {

    /**
     * 用于状态机持久化的mapper初始化为bean
     */
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer mapperScannerConfigurer = new MapperScannerConfigurer();
        mapperScannerConfigurer.setBasePackage("com.itxinfei.housekeeping.statemachine.mapper");
        return mapperScannerConfigurer;
    }
}
