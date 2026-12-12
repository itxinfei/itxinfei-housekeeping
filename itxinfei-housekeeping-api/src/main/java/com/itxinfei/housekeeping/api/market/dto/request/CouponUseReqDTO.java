package com.itxinfei.housekeeping.api.market.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;



@Data

@Schema(description = "优惠券使用模型")

public class CouponUseReqDTO {

    @Schema(description = "优惠券id")

    private Long id;

    @Schema(description = "订单id")

    private Long ordersId;

    @Schema(description = "总金额")

    private BigDecimal totalAmount;

    @Schema(description = "城市编码（活动适用范围兜底校验）")

    private String cityCode;

    @Schema(description = "服务项id（活动适用范围兜底校验）")

    private Long serveItemId;

}

