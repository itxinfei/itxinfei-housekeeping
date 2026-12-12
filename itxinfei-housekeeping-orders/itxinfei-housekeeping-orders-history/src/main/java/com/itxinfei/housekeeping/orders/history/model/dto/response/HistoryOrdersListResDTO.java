package com.itxinfei.housekeeping.orders.history.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



@Schema(description = "历史订单列表模型")

@Data

public class HistoryOrdersListResDTO {

    @Schema(description = "订单编号")

    private Long id;

    @Schema(description = "服务类型名称")

    private String serveTypeName;

    @Schema(description = "服务名称")

    private String serveItemName;

    @Schema(description = "订单金额，即实付金额")

    private BigDecimal orderAmount;

    @Schema(description = "预约时间")

    private LocalDateTime serveStartTime;

    @Schema(description = "排序时间，对应服务完成时间；服务取消时间；退款时间")

    private LocalDateTime sortTime;

    @Schema(description = "订单状态,500：订单完成,600：已取消，700：已关闭(即已退款)")

    private Integer ordersStatus;

    @Schema(description = "服务图片")

    private String serveItemImg;

    @Schema(description = "交易状态，2：未付款，4：退款成功")

    private Integer payStatus;

    @Schema(description = "服务地址")

    private String serveAddress;



}

