package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 准入材料审核请求体（S4-B2）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "准入材料审核请求体")
public class CertMaterialVerifyReqDTO {

    @Schema(description = "是否通过：true 通过 / false 驳回", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean approved;

    @Schema(description = "驳回原因（驳回时必填）")
    private String rejectReason;
}
