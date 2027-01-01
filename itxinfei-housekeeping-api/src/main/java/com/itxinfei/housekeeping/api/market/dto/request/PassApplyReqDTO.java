package com.itxinfei.housekeeping.api.market.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 次卡下单核销请求（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "次卡下单核销请求")
public class PassApplyReqDTO {

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "次卡id")
    private Long passId;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "本单上门费（orders 快照值，用于拆分折扣/免上门）")
    private BigDecimal visitFee;

    @Schema(description = "阶梯折扣率（S3-A2，orders 侧锁价算好；空或 1.0000 表示无阶梯折扣）")
    private BigDecimal tierRate;
}
