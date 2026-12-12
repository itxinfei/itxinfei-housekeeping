package com.itxinfei.housekeeping.market.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



@Data

public class SeizeCouponReqDTO {

    @Schema(description = "活动id")

    @NotNull(message = "请求失败")

    private Long id;

    @Schema(description = "当前用户城市编码，可空；传入时按活动城市范围校验")

    private String cityCode;

}

