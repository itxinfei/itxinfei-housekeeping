package com.itxinfei.housekeeping.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 准入材料类型（S4-B1）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Getter
@AllArgsConstructor
public enum CertMaterialTypeEnum {

    ID_CARD(1, "身份证"),
    HEALTH_CERT(2, "健康证"),
    NO_CRIME(3, "无犯罪承诺"),
    SKILL_CERT(4, "技能证书"),
    TRAINING_PASS(5, "培训/考试合格");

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
    public static CertMaterialTypeEnum of(Integer code) {
        if (code == null) {
            return null;
        }
        for (CertMaterialTypeEnum item : values()) {
            if (item.code == code) {
                return item;
            }
        }
        return null;
    }
}
