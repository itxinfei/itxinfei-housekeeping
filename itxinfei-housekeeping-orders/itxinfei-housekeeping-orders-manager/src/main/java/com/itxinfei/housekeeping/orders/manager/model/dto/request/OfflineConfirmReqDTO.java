package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 线下收款确认请求（现金/对公转账到账后由运营提交）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
public class OfflineConfirmReqDTO {

    @Schema(description = "订单id")
    private Long orderId;

    @Schema(description = "实收金额，必须与订单实付金额一致")
    private BigDecimal actualAmount;

    @Schema(description = "备注，如现金收款、对公转账到账")
    private String memo;

    @Schema(description = "操作人标识")
    private String operator;
}
