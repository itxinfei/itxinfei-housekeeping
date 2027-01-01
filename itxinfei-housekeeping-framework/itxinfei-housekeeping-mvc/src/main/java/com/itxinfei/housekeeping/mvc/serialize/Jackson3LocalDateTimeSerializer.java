package com.itxinfei.housekeeping.mvc.serialize;

import com.itxinfei.housekeeping.common.utils.DateUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson3 LocalDateTime 序列化器：输出 {@code yyyy-MM-dd HH:mm:ss} 字符串。
 *
 * @author itxinfei（心飞为你飞）
 */
public class Jackson3LocalDateTimeSerializer extends ValueSerializer<LocalDateTime> {

    /**
     * 单例
     */
    public static final Jackson3LocalDateTimeSerializer INSTANCE = new Jackson3LocalDateTimeSerializer();

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DateUtils.DEFAULT_DATE_TIME_FORMAT);

    @Override
    public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext ctxt) {
        if (value != null) {
            gen.writeString(FORMATTER.format(value));
        }
    }
}
