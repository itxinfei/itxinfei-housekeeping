package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * @author itxinfei（心飞为你飞）

 */

@Schema(description = "接单模型")

@Data

public class OrdersDispatchRejectReqDTO {

    @Schema(description = "派单id", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "接单失败")

    private Long id;

    @Schema(description = "拒单原因", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "拒单失败")

    private String rejectReason;

}

