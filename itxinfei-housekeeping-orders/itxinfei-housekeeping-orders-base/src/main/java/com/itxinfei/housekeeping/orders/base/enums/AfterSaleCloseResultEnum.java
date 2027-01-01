package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 售后工单结案结论（需求文档 26 §2.2、§2.3）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum AfterSaleCloseResultEnum {

    REDO(1, "重做"),
    REFUND(2, "退款"),
    COMPENSATE(3, "补偿"),
    REJECT(4, "驳回"),
    NO_DUTY(5, "无责"),
    INSURANCE(6, "走保险");

    private final Integer result;
    private final String desc;

    /** 需要资金凭证（退款单号或补偿金额）的结论 */
    public boolean needMoneyProof() {
        return this == REFUND || this == COMPENSATE;
    }

    public static AfterSaleCloseResultEnum codeOf(Integer result) {
        for (AfterSaleCloseResultEnum value : values()) {
            if (value.result.equals(result)) {
                return value;
            }
        }
        return null;
    }
}
