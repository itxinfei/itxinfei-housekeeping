package com.itxinfei.housekeeping.trade.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单保障状态（需求文档 26 §3.2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum InsuranceStatusEnum {

    WAIT_ISSUE(0, "待出单", "保障准备中"),
    EFFECTIVE(1, "已生效", "已生效"),
    CANCELED(2, "已退保", "已退保"),
    FAILED(3, "出单失败", "保障未生效"),
    CLAIMED(4, "已理赔", "已理赔");

    private final Integer status;
    private final String desc;
    private final String consumerDesc;

    public static InsuranceStatusEnum codeOf(Integer status) {
        for (InsuranceStatusEnum value : values()) {
            if (value.status.equals(status)) {
                return value;
            }
        }
        return null;
    }
}
