package com.xinfei.mvc.config;

import com.xinfei.mvc.serialize.Jackson3ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.Serializers;

import java.math.BigInteger;

/**
 * Jackson 序列化全局配置。
 *
 * <p>Spring Boot 4 默认装配 Jackson3（{@code tools.jackson}）的 {@code JsonMapper}，
 * 这里通过 {@link JsonMapperBuilderCustomizer} 把 Long / BigInteger 序列化为字符串，
 * 避免雪花 ID 超过 JS 安全整数范围（2^53）后在前端被 Number 精度截断。
 *
 * @author itxinfei
 */
@Configuration
@ConditionalOnClass(ObjectMapper.class)
public class JsonConfig {

    /**
     * Long / BigInteger 转字符串，防止大整数前端精度丢失。
     *
     * @return Jackson3 mapper 定制器
     */
    @Bean
    public JsonMapperBuilderCustomizer longToStringJsonCustomizer() {
        return builder -> builder.serializerFactory(
                builder.serializerFactory().withAdditionalSerializers(new Serializers.Base() {
                    @Override
                    public ValueSerializer<?> findSerializer(SerializationConfig config, JavaType type,
                                                             BeanDescription.Supplier supplier, JsonFormat.Value format) {
                        Class<?> rawClass = type.getRawClass();
                        if (rawClass == Long.class || rawClass == long.class || rawClass == BigInteger.class) {
                            return Jackson3ToStringSerializer.INSTANCE;
                        }
                        return null;
                    }
                })
        );
    }
}
