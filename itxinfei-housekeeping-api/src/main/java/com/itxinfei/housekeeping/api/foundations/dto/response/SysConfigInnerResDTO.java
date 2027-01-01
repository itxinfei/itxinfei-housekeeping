package com.itxinfei.housekeeping.api.foundations.dto.response;

import lombok.Data;

/**
 * 参数中心配置值（内部批量读取）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Data
public class SysConfigInnerResDTO {

    /** 配置键 */
    private String configKey;

    /** 配置值（未命中为 null） */
    private String value;
}
