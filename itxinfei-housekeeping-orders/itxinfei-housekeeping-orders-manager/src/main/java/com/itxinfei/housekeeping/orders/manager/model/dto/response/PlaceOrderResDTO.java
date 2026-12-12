package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * @author itxinfei

 */

@Schema(description = "下单响应信息")

@Data

@NoArgsConstructor

@AllArgsConstructor

public class PlaceOrderResDTO {

    @Schema(description = "订单id")

    private Long id;

}

