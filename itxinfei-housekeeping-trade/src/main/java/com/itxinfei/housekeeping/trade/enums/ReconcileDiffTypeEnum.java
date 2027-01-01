package com.itxinfei.housekeeping.trade.enums;

/**
 * 对账差异类型枚举（GAP-PAY-003）
 *
 * @author itxinfei（心飞为你飞）
 */
public enum ReconcileDiffTypeEnum {

    /**
     * 本地有渠道无：本地记成功但渠道查无此单（可能未真正支付/退款）
     */
    LOCAL_ONLY("LOCAL_ONLY", "本地有渠道无"),

    /**
     * 渠道有本地无：渠道侧成功但本地回调丢失
     */
    CHANNEL_ONLY("CHANNEL_ONLY", "渠道有本地无"),

    /**
     * 金额不符
     */
    AMOUNT_MISMATCH("AMOUNT_MISMATCH", "金额不符"),

    /**
     * 状态不符
     */
    STATE_MISMATCH("STATE_MISMATCH", "状态不符"),

    /**
     * 本地僵死：长时间停留在中间态且渠道侧已终态
     */
    STUCK("STUCK", "本地僵死");

    private final String code;
    private final String value;

    ReconcileDiffTypeEnum(String code, String value) {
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
