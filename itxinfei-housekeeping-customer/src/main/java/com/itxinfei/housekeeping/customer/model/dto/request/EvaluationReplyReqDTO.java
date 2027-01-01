package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端评价回复请求
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价回复请求")
public class EvaluationReplyReqDTO {

    @Schema(description = "评价id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "回复内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String replyContent;
}
