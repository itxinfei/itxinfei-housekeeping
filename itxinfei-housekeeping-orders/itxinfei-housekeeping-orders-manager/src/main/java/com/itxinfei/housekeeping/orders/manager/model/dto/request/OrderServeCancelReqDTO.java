package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务取消模型")

public class OrderServeCancelReqDTO {

    @Schema(description = "服务单id", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "操作失败")

    private Long id;



    @Schema(description = "取消原因", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "操作失败")

    private String cancelReason;



}

