package com.itxinfei.housekeeping.orders.base.config;

import com.itxinfei.housekeeping.orders.base.properties.DispatchProperties;
import com.itxinfei.housekeeping.orders.base.properties.ExecutorProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan({"com.itxinfei.housekeeping.orders.base.service","com.itxinfei.housekeeping.orders.base.handler","com.itxinfei.housekeeping.orders.base.config"})
// 用全限定 bean 名，避免与各 orders 服务中同名 Mapper 接口（如 HistoryOrdersSyncMapper）撞名
@MapperScan(basePackages = "com.itxinfei.housekeeping.orders.base.mapper",
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@Import({OrderStateMachine.class})
@EnableConfigurationProperties({DispatchProperties.class, ExecutorProperties.class})
public class AutoImportConfiguration {
}
