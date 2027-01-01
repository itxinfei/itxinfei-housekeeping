package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端评价审核请求（GAP-EVL-001 人工队列）
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价审核请求")
public class EvaluationAuditReqDTO {

    @Schema(description = "审核结果，1：通过，2：驳回", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "审核备注/驳回原因（驳回时必填）")
    private String remark;
}
