package com.itxinfei.housekeeping.mvc.config;

import com.itxinfei.housekeeping.mvc.serialize.Jackson3BigDecimalSerializer;
import com.itxinfei.housekeeping.mvc.serialize.Jackson3LocalDateTimeDeserializer;
import com.itxinfei.housekeeping.mvc.serialize.Jackson3LocalDateTimeSerializer;
import com.itxinfei.housekeeping.mvc.serialize.Jackson3ToStringSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.module.SimpleModule;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;

/**
 * Jackson 序列化全局配置。
 *
 * <p>Spring Boot 4 默认装配 Jackson3（{@code tools.jackson}）的 {@code JsonMapper}，
 * 这里通过 {@link JsonMapperBuilderCustomizer} 注册全局类型序列化器：
 * <ul>
 *     <li>Long / BigInteger 转字符串，避免雪花 ID 超过 JS 安全整数范围（2^53）被 Number 截断；</li>
 *     <li>LocalDateTime 输出 {@code yyyy-MM-dd HH:mm:ss}；</li>
 *     <li>BigDecimal 保留两位小数（向下取整）后输出字符串。</li>
 * </ul>
 *
 * @author itxinfei（心飞为你飞）
 */
@Configuration
@ConditionalOnClass(ObjectMapper.class)
public class JsonConfig {

    /**
     * 全局类型序列化器定制。
     *
     * @return Jackson3 mapper 定制器
     */
    @Bean
    public JsonMapperBuilderCustomizer globalJsonCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("itxinfei-housekeeping-global-serializers");
            module.addSerializer(Long.class, Jackson3ToStringSerializer.INSTANCE);
            module.addSerializer(BigInteger.class, Jackson3ToStringSerializer.INSTANCE);
            module.addSerializer(BigDecimal.class, Jackson3BigDecimalSerializer.INSTANCE);
            module.addSerializer(LocalDateTime.class, Jackson3LocalDateTimeSerializer.INSTANCE);
            module.addDeserializer(LocalDateTime.class, Jackson3LocalDateTimeDeserializer.INSTANCE);
            builder.addModule(module);
        };
    }
}
