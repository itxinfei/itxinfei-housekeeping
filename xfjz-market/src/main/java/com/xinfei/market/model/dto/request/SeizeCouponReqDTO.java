package com.xinfei.market.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



@Data

public class SeizeCouponReqDTO {

    @Schema(description = "活动id")

    @NotNull(message = "请求失败")

    private Long id;

}

