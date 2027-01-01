package com.itxinfei.housekeeping.mvc.serialize;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * Jackson3 通用 ToString 序列化器。
 *
 * <p>将 Long / BigInteger 等大整数序列化为字符串，避免其到达前端后被
 * JS Number 按双精度浮点解析而发生精度截断（雪花 ID 超过 2^53 安全整数范围）。
 *
 * @author itxinfei（心飞为你飞）
 */
public class Jackson3ToStringSerializer extends ValueSerializer<Object> {

    /**
     * 单例
     */
    public static final Jackson3ToStringSerializer INSTANCE = new Jackson3ToStringSerializer();

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
        if (value != null) {
            gen.writeString(value.toString());
        }
    }
}
