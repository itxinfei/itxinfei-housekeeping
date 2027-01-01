package com.itxinfei.housekeeping.orders.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 服务承诺编码（需求文档 26 §4.1）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Getter
@AllArgsConstructor
public enum PromiseCodeEnum {

    LATE("LATE", "超时必赔"),
    REDO("REDO", "不满意重做");

    private final String code;
    private final String desc;
}
