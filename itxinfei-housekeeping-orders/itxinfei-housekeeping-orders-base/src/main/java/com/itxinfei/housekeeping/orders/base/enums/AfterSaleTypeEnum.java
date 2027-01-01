package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 售后工单类型（需求文档 26 §2.2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum AfterSaleTypeEnum {

    DAMAGE(1, "物品损坏"),
    ADD_ITEM(2, "服务加项争议"),
    QUALITY(3, "质量投诉"),
    LATE(4, "超时"),
    NO_SHOW(5, "爽约"),
    OTHER(6, "其他");

    private final Integer type;
    private final String desc;

    /**
     * 未结案时是否拦截服务者完工：仅损坏与质量投诉两类（需求文档 26 §2.6）
     */
    public boolean isBlockFinish() {
        return this == DAMAGE || this == QUALITY;
    }

    public static AfterSaleTypeEnum codeOf(Integer type) {
        for (AfterSaleTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }
}
