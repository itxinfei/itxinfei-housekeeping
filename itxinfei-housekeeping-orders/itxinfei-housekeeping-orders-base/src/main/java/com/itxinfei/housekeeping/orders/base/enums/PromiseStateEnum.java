package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 承诺命中记录状态（需求文档 26 §4.2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum PromiseStateEnum {

    JUDGED(0, "已判定待发放"),
    ISSUED(1, "已发放"),
    FAILED(2, "发放失败"),
    GIVEN_UP(3, "客户放弃");

    private final Integer state;
    private final String desc;
}
