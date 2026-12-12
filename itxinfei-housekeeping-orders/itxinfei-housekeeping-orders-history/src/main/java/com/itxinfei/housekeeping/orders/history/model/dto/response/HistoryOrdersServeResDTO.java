package com.itxinfei.housekeeping.orders.history.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



@Schema(description = "历史服务单列表信息")

@Data

public class HistoryOrdersServeResDTO {

    @Schema(description = "订单编号")

    private Long id;

    @Schema(description = "服务类型名称")

    private String serveTypeName;

    @Schema(description = "服务名称")

    private String serveItemName;

    @Schema(description = "订单金额，即实付金额")

    private BigDecimal ordersAmount;

    @Schema(description = "预约时间")

    private LocalDateTime serveStartTime;

    @Schema(description = "排序时间")

    private LocalDateTime sortTime;

    @Schema(description = "服务端订单状态,3：服务完成，4：已取消")

    private Integer serveStatus;

    @Schema(description = "服务图片")

    private String serveItemImg;

    @Schema(description = "实际服务开始时间")

    private LocalDateTime realServeStartTime;

    @Schema(description = "实际服务结束时间")

    private LocalDateTime realServeEndTime;

    @Schema(description = "服务地址")

    private String serveAddress;

}

