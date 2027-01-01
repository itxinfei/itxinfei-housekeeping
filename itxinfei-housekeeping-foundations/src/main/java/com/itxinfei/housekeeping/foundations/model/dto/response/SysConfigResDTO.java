package com.itxinfei.housekeeping.foundations.model.dto.response;

import lombok.Data;

/**
 * 配置项展示（运营端参数中心 / 内部批量读取）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Data
public class SysConfigResDTO {

    private Long id;

    /** 配置键 */
    private String configKey;

    /** 范围类型 */
    private String scopeType;

    /** 范围值 */
    private String scopeValue;

    /** 当前值（敏感项掩码） */
    private String value;

    /** 值类型 */
    private String valueType;

    /** 平台默认值 */
    private String defaultValue;

    /** 最小值 */
    private String minValue;

    /** 最大值 */
    private String maxValue;

    /** 枚举可选值（JSON） */
    private String enumOptions;

    /** 单位 */
    private String unit;

    /** 中文名 */
    private String nameCn;

    /** 说明 */
    private String description;

    /** 影响面说明 */
    private String impact;

    /** 是否敏感 */
    private Boolean sensitive;

    /** 状态：1生效 0停用 */
    private Integer status;

    /** 更新人 */
    private Long updateBy;

    /** 更新时间 */
    private String updateTime;
}
