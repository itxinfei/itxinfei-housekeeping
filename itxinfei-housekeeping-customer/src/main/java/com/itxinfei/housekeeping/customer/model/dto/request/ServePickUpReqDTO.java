package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "接单设置")

public class ServePickUpReqDTO {



    /**

     * 是否开启接单设置

     */

    @Schema(description = "是否开启接单设置设置,0:关闭接单，1：开启接单")

    private Integer canPickUp;

}

