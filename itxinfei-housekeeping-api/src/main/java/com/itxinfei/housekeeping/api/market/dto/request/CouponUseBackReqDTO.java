package com.itxinfei.housekeeping.api.market.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Schema(description = "优惠券使用退回请求模型")

@Data

public class CouponUseBackReqDTO {

    @Schema(description = "优惠券id")

    private Long id;

    @Schema(description = "订单id")

    private Long ordersId;

    @Schema(description = "用户id")

    private Long userId;

}

