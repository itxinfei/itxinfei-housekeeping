package com.itxinfei.housekeeping.trade.enums;

/**
 * 对账差异处理状态枚举（GAP-PAY-003）
 *
 * @author itxinfei（心飞为你飞）
 */
public enum ReconcileHandleStatusEnum {

    /**
     * 待处理
     */
    OPEN("OPEN", "待处理"),

    /**
     * 已处理
     */
    RESOLVED("RESOLVED", "已处理"),

    /**
     * 忽略（核实后无需处理）
     */
    IGNORED("IGNORED", "忽略");

    private final String code;
    private final String value;

    ReconcileHandleStatusEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
