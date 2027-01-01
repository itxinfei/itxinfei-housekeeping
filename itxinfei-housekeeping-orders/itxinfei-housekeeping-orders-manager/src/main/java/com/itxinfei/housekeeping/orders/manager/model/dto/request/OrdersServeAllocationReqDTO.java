package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

public class OrdersServeAllocationReqDTO {



    @Schema(description = "服务单id")

    @NotNull(message = "人员分配失败")

    private Long id;

    @Schema(description = "服务人员id")

    @NotNull(message = "人员分配失败")

    private Long institutionStaffId;

}

