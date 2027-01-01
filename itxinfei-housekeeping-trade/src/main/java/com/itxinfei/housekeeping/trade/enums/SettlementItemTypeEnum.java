package com.itxinfei.housekeeping.trade.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 结算单明细类型枚举（Sprint4 S4-A1，GAP-SET-001）
 *
 * @author itxinfei（心飞为你飞）
 */
public enum SettlementItemTypeEnum {

    /**
     * 订单收入
     */
    ORDER_INCOME(1, "订单收入"),

    /**
     * 退款扣回（已结算后退款，下期扣回，正数表示扣）
     */
    REFUND_DEDUCT(2, "退款扣回"),

    /**
     * 违规罚金
     */
    PENALTY(3, "罚金"),

    /**
     * 人工调整（必填原因）
     */
    ADJUST(4, "人工调整"),

    /**
     * 平台补贴（券/权益/免上门费中平台承担部分）
     */
    PLATFORM_SUBSIDY(5, "平台补贴"),

    /**
     * 券分摊（机构承担的平台券/机构券部分）
     */
    COUPON_SHARE(6, "券分摊");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String value;

    SettlementItemTypeEnum(Integer code, String value) {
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
