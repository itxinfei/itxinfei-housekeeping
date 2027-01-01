package com.itxinfei.housekeeping.trade.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 结算单状态枚举（Sprint4 S4-A4，GAP-SET-001）
 *
 * <p>状态机：1 待生成 → 2 待确认 →（确认）3 已确认 →（打款）4 已打款 →（归档）5 已归档；
 * 2 待确认 →（异议）6 有异议 →（运营处理）2 待确认。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public enum SettlementStatusEnum {

    /**
     * 待生成
     */
    INIT(1, "待生成"),

    /**
     * 待确认
     */
    WAIT_CONFIRM(2, "待确认"),

    /**
     * 已确认
     */
    CONFIRMED(3, "已确认"),

    /**
     * 已打款
     */
    PAID(4, "已打款"),

    /**
     * 已归档
     */
    ARCHIVED(5, "已归档"),

    /**
     * 有异议
     */
    DISPUTED(6, "有异议");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String value;

    SettlementStatusEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
