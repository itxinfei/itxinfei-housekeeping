package com.itxinfei.housekeeping.api.market.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 承诺补偿定向赠券响应模型
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-25
 */
@Data
@Schema(description = "承诺补偿定向赠券响应模型")
public class CompensationCouponResDTO {

    @Schema(description = "落库优惠券id")
    private Long couponId;

    @Schema(description = "券面额")
    private BigDecimal discountAmount;

    @Schema(description = "有效期截止时间")
    private LocalDateTime validityTime;
}
