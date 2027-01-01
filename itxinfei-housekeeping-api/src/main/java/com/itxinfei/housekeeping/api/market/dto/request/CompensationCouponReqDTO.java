package com.itxinfei.housekeeping.api.market.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 承诺补偿定向赠券请求模型（PRM-001：超时/承诺命中后由订单服务内部调用，不对 C 端暴露）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-25
 */
@Data
@Schema(description = "承诺补偿定向赠券请求模型")
public class CompensationCouponReqDTO {

    @Schema(description = "受赠用户id")
    private Long userId;

    @Schema(description = "补偿活动id（内置系统补偿活动）")
    private Long activityId;

    @Schema(description = "补偿券面额（无门槛直减金额）")
    private BigDecimal discountAmount;

    @Schema(description = "有效期天数，可空，默认 30 天")
    private Integer validityDays;

    @Schema(description = "券名称，可空，默认取活动名称")
    private String name;

    @Schema(description = "来源订单id（追溯用）")
    private Long ordersId;

    @Schema(description = "城市编码，可空")
    private String cityCode;
}
