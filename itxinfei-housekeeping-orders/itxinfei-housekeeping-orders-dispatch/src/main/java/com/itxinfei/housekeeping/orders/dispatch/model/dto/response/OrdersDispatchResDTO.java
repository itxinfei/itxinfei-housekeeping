package com.itxinfei.housekeeping.orders.dispatch.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "派单列表")

public class OrdersDispatchResDTO {

    @Schema(description = "派单id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveTypeName;

    @Schema(description = "服务项名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveItemName;

    @Schema(description = "服务费", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal serveFee;

    @Schema(description = "预约时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime serveStartTime;

    @Schema(description = "服务地址", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveAddress;

    @Schema(description = "服务项图片", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveItemImg;

    @Schema(description = "订单金额", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal ordersAmount;



}

