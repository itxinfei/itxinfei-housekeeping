package com.itxinfei.housekeeping.shardingsphere.config;

import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 *
 * <p><b>自定义占位符 #{...}</b>：ShardingSphere 原生 YAML 解析不经过 Spring Environment，
 * 且 YAML 内大量 {@code ${...}} 是 ShardingSphere 自己的 Groovy 分片表达式，
 * 因此这里只识别自定义前缀 {@code #{KEY}}（写在 password 等敏感字段上，如
 * {@code password: "#{NACOS_PASSWORD}"}），替换来源为 Spring Environment
 * （Nacos 下发配置、JVM -D 参数、操作系统环境变量均可）。
 * 取值缺失时启动即失败并指明变量名，不会静默使用假口令连接数据库；
 * 不含 {@code #{...}} 的配置行为与原先完全一致。
 */
@AutoConfiguration
@AutoConfigureBefore(DataSourceAutoConfiguration.class)
@ImportAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
public class ShardingSphereAutoConfiguration {

    /**
     * 自定义环境变量占位符：#{KEY}，刻意区别于 ShardingSphere 的分片表达式 ${...}。
     */
    private static final Pattern ENV_PATTERN = Pattern.compile("#\\{([A-Za-z0-9_.]+)}");

    @Value("${spring.profiles.active:dev}")
    private String profile;

    @Bean
    @Primary
    public DataSource shardingSphereDataSource(ResourceLoader resourceLoader, Environment environment) throws IOException, SQLException {
        String location = "classpath:shardingsphere-jdbc-" + profile + ".yml";
        try (InputStream inputStream = resourceLoader.getResource(location).getInputStream()) {
            String yaml = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            yaml = resolveEnvPlaceholders(yaml, environment);
            return YamlShardingSphereDataSourceFactory.createDataSource(yaml.getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * 将 YAML 中的 #{KEY} 替换为环境取值；KEY 未定义时抛异常（快速失败）。
     */
    // 包级可见：供同包单元测试直接验证占位符解析行为
    String resolveEnvPlaceholders(String yaml, Environment environment) {
        Matcher matcher = ENV_PATTERN.matcher(yaml);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = environment.getProperty(key);
            if (value == null) {
                throw new IllegalStateException(
                        "分片数据源配置引用了未定义的环境变量: " + key + "（检查 Nacos 下发配置 / JVM -D 参数 / 操作系统环境变量）");
            }
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }
}
