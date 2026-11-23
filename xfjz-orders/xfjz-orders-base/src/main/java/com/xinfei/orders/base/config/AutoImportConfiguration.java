package com.xinfei.orders.base.config;

import com.xinfei.orders.base.properties.DispatchProperties;
import com.xinfei.orders.base.properties.ExecutorProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"com.xinfei.orders.base.service","com.xinfei.orders.base.handler","com.xinfei.orders.base.config"})
@MapperScan("com.xinfei.orders.base.mapper")
@Import({OrderStateMachine.class})
@EnableConfigurationProperties({DispatchProperties.class, ExecutorProperties.class})
public class AutoImportConfiguration {
}
