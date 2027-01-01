package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 运营端评价举报处理入参（OP-EVL-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价举报处理入参")
public class EvaluationReportHandleReqDTO {

    /**
     * 处理动作：hide 隐藏评价并警告用户 / reject 驳回举报
     */
    @Schema(description = "处理动作：hide 隐藏评价/警告用户，reject 驳回举报")
    private String action;

    /**
     * 处理说明（必填）
     */
    @NotBlank(message = "处理说明不能为空")
    @Schema(description = "处理说明")
    private String remark;
}
