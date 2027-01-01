package com.itxinfei.housekeeping.customer.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端评价举报分页查询入参（OP-EVL-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价举报分页查询入参")
public class EvaluationReportPageReqDTO extends PageQueryDTO {

    @Schema(description = "处理状态：0 待处理，1 已处理，2 驳回举报")
    private Integer status;

    @Schema(description = "举报原因")
    private Integer reason;

    @Schema(description = "评价id")
    private String evaluationId;
}
