package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 售后工单状态（需求文档 26 §2.3）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum AfterSaleStatusEnum {

    WAIT_ACCEPT(0, "待受理"),
    PROCESSING(1, "处理中"),
    WAIT_SUPPLY(2, "待客户补充"),
    RESOLVED(3, "已解决"),
    CLOSED(4, "已关闭");

    private final Integer status;
    private final String desc;

    /** 未结案：占完工拦截、占同单同类型唯一名额 */
    public static boolean isOpen(Integer status) {
        return status != null && (status == WAIT_ACCEPT.status || status == PROCESSING.status || status == WAIT_SUPPLY.status);
    }

    public boolean equals(Integer status) {
        return status != null && status.equals(this.status);
    }

    public static AfterSaleStatusEnum codeOf(Integer status) {
        for (AfterSaleStatusEnum value : values()) {
            if (value.status.equals(status)) {
                return value;
            }
        }
        return null;
    }
}
