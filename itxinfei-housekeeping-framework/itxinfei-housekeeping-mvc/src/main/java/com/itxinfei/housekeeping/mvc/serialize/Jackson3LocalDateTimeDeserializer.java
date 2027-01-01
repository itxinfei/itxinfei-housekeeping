package com.itxinfei.housekeeping.mvc.serialize;

import com.itxinfei.housekeeping.common.utils.DateUtils;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson3 LocalDateTime 反序列化器：优先按 {@code yyyy-MM-dd HH:mm:ss} 解析，
 * 失败再回退 ISO-8601（如 {@code 2026-11-28T10:00:00}）。
 *
 * <p>与 {@link Jackson3LocalDateTimeSerializer} 对称：出站统一输出带空格的格式，
 * 入站要能同时兼容两种写法，否则 Feign 对端按本地格式返回的时间字符串会解码失败。
 *
 * @author itxinfei（心飞为你飞）
 */
public class Jackson3LocalDateTimeDeserializer extends ValueDeserializer<LocalDateTime> {

    /**
     * 单例
     */
    public static final Jackson3LocalDateTimeDeserializer INSTANCE = new Jackson3LocalDateTimeDeserializer();

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DateUtils.DEFAULT_DATE_TIME_FORMAT);

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) {
        if (p == null || p.currentToken() == JsonToken.VALUE_NULL) {
            return null;
        }
        String text = p.getString();
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text, FORMATTER);
        } catch (Exception ignore) {
            // 非项目标准格式时回退 ISO-8601
            return LocalDateTime.parse(text);
        }
    }
}
