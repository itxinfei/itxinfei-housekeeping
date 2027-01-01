package com.itxinfei.housekeeping.mvc.serialize;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Jackson3 BigDecimal 序列化器：保留两位小数（向下取整）后输出字符串。
 *
 * @author itxinfei（心飞为你飞）
 */
public class Jackson3BigDecimalSerializer extends ValueSerializer<BigDecimal> {

    /**
     * 单例
     */
    public static final Jackson3BigDecimalSerializer INSTANCE = new Jackson3BigDecimalSerializer();

    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializationContext ctxt) {
        if (value != null) {
            gen.writeString(value.setScale(2, RoundingMode.DOWN).toString());
        }
    }
}
