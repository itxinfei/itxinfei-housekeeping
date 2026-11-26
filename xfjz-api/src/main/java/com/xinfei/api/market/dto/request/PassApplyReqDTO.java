package com.xinfei.api.market.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 次卡下单核销请求（MK-CARD-001）
 * </p>
 *
 * @author itxinfei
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
}
