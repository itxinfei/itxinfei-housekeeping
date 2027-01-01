package com.itxinfei.housekeeping.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 准入考试类型（S4-B3 三关顺序不可跳）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Getter
@AllArgsConstructor
public enum CertExamTypeEnum {

    ONBOARDING(1, "入驻培训"),
    SERVICE_AWARENESS(2, "服务意识"),
    SERVICE_SOP(3, "服务项SOP");

    /**
     * 类型值
     */
    private final int code;

    /**
     * 描述
     */
    private final String description;

    /**
     * 按 code 取枚举，找不到返回 null。
     */
    public static CertExamTypeEnum of(Integer code) {
        if (code == null) {
            return null;
        }
        for (CertExamTypeEnum item : values()) {
            if (item.code == code) {
                return item;
            }
        }
        return null;
    }
}
