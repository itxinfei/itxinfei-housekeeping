package com.itxinfei.housekeeping.shardingsphere.config;

import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ResourceLoader;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;

/**
 * ShardingSphere 分片数据源自动配置。
 *
 * <p>读取 classpath 下的 {@code shardingsphere-jdbc-${spring.profiles.active:dev}.yml}，
 * 通过 {@link YamlShardingSphereDataSourceFactory} 构建分片数据源并注册为 {@code @Primary} DataSource，
 * 供 MyBatis-Plus / 事务管理器等复用。
 *
 * <p>同时排除 Spring Boot 默认的 {@link DataSourceAutoConfiguration}，避免因缺少
 * {@code spring.datasource.url} 而创建默认数据源失败。
 *
 * <p>该配置由 {@code META-INF/spring/...AutoConfiguration.imports} 自动注册，
 * 依赖方（orders-manager / orders-seize / orders-dispatch）无需额外配置。
 */
@AutoConfiguration
@AutoConfigureBefore(DataSourceAutoConfiguration.class)
@ImportAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
public class ShardingSphereAutoConfiguration {

    @Value("${spring.profiles.active:dev}")
    private String profile;

    @Bean
    @Primary
    public DataSource shardingSphereDataSource(ResourceLoader resourceLoader) throws IOException, SQLException {
        String location = "classpath:shardingsphere-jdbc-" + profile + ".yml";
        try (InputStream inputStream = resourceLoader.getResource(location).getInputStream()) {
            return YamlShardingSphereDataSourceFactory.createDataSource(inputStream.readAllBytes());
        }
    }
}
