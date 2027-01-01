package com.itxinfei.housekeeping.api.publics.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 通知类短信下发请求（内部 Feign 契约）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "通知类短信下发请求")
public class NotifySmsSendReqDTO {

    @Schema(description = "下发手机号码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Schema(description = "通知类型编码，见 NotifySmsTypeEnum", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "模板占位变量，key 与模板 {key} 对应")
    private Map<String, Object> params;
}
