package com.xinfei.api.market.dto.request;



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

}

