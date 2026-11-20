package com.xinfei.statemachine.config;

import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * 状态机配置
 *
 * @author itxinfei
 **/
@ComponentScan(value = {"com.xinfei.statemachine"})
public class StateConfiguration {

    /**
     * 用于状态机持久化的mapper初始化为bean
     */
    @Bean
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer mapperScannerConfigurer = new MapperScannerConfigurer();
        mapperScannerConfigurer.setBasePackage("com.xinfei.statemachine.mapper");
        return mapperScannerConfigurer;
    }
}
