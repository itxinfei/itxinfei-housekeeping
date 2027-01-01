package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营结案
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "工单结案")
public class AfterSaleResolveReqDTO {

    @Schema(description = "结案结论，1重做 2退款 3补偿 4驳回 5无责")
    @NotNull(message = "请选择结案结论")
    private Integer closeResult;

    @Schema(description = "补偿金额，结论为补偿时必填")
    private BigDecimal compensateAmount;

    @Schema(description = "退款单号，结论为退款时必填（先走既有退款流程）")
    private String refundNo;

    @Schema(description = "结案说明")
    private String remark;
}
