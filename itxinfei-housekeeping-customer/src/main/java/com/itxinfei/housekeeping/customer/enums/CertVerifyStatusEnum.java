package com.itxinfei.housekeeping.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 材料审核状态（S4-B1）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Getter
@AllArgsConstructor
public enum CertVerifyStatusEnum {

    PENDING(0, "待审"),
    APPROVED(1, "通过"),
    REJECTED(2, "驳回");

    /**
     * 状态值
     */
    private final int code;

    /**
     * 描述
     */
    private final String description;
}
