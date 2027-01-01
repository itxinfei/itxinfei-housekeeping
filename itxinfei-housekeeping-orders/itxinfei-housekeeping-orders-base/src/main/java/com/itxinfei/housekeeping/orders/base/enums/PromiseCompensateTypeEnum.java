package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 承诺补偿方式（需求文档 26 §4.2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum PromiseCompensateTypeEnum {

    COUPON(1, "券"),
    REFUND(2, "退款"),
    FREE(3, "免单"),
    REDO(4, "重做");

    private final Integer type;
    private final String desc;
}
