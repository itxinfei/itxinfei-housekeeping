package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 售后工单来源（需求文档 26 §2.2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum AfterSaleSourceEnum {

    CONSUMER(1, "客户"),
    WORKER(2, "服务者"),
    OPERATION(3, "运营"),
    SYSTEM(4, "系统");

    private final Integer source;
    private final String desc;
}
