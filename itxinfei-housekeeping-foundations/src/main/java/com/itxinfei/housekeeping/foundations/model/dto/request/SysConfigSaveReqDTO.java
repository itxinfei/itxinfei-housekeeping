package com.itxinfei.housekeeping.foundations.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 运营端 - 配置保存请求（需求文档 13 §5.2，保存即校验拦截）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Data
public class SysConfigSaveReqDTO {

    /** 配置键 */
    @NotBlank(message = "配置键不能为空")
    private String configKey;

    /** 范围类型：GLOBAL/CITY */
    @NotBlank(message = "范围类型不能为空")
    private String scopeType;

    /** 范围值（CITY 时为城市码，GLOBAL 时为空） */
    @Size(max = 64, message = "范围值长度不能超过 64")
    private String scopeValue;

    /** 新值 */
    @NotBlank(message = "配置值不能为空")
    @Size(max = 512, message = "配置值长度不能超过 512")
    private String value;

    /** 变更原因 */
    @Size(max = 512, message = "变更原因长度不能超过 512")
    private String reason;
}
