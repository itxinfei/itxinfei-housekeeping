package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@AllArgsConstructor

@NoArgsConstructor

@Schema(description = "服务单状态的数量")

public class OrdersServeStatusNumResDTO {

    @Schema(description = "未分配", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long noAllocation;

    @Schema(description = "未开始服务", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long noServed;

    @Schema(description = "服务中，待服务完成", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long serving;



    public static OrdersServeStatusNumResDTO empty() {

        return new OrdersServeStatusNumResDTO(0L,0L,0L);

    }

}

