package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "抢单模型")

public class OrdersSeizeReqDTO {

    /**

     * 抢单id

     */

    @Schema(description = "抢单id")

    private Long id;

}

