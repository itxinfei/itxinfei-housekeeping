package com.itxinfei.housekeeping.api.market.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;



@Data

@Schema(description = "优惠券使用返回信息模型")

public class CouponUseResDTO {

    @Schema(description = "优惠金额")

    private BigDecimal discountAmount;

}

