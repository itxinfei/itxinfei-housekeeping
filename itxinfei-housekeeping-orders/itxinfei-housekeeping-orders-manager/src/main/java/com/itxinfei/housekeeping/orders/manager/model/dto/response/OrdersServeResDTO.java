package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务分页查询相关模型")

public class OrdersServeResDTO {



    @Schema(description = "服务单id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long id;



    @Schema(description = "服务分类名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveTypeName;



    @Schema(description = "服务名称")

    private String serveItemName;



    @Schema(description = "服务地址", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveAddress;



    @Schema(description = "服务开始时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime serveStartTime;



    @Schema(description = "服务图片地址")

    private String serveItemImg;



    @Schema(description = "订单金额", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal ordersAmount;



    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime createTime;



    @Schema(description = "服务状态：服务状态，0：待分配，1：待服务，2：服务中，3：服务完成，4：已取消，5：被退单")

    private Integer serveStatus;



    @Schema(description = "取消时间")

    private LocalDateTime cancelTime;



    @Schema(description = "实际服务开始时间")

    private LocalDateTime realServeStartTime;



    @Schema(description = "实际服务结束时间")

    private LocalDateTime realServeEndTime;



    @Schema(description = "订单id")

    private Long ordersId;



    @Schema(description = "排序字段")

    private Long sortBy;





}

