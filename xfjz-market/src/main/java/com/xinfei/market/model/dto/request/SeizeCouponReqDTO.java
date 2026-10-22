package com.xinfei.market.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.Null;



@Data

public class SeizeCouponReqDTO {

    @Schema(description = "活动id")

    @Null(message = "请求失败")

    private Long id;

}

