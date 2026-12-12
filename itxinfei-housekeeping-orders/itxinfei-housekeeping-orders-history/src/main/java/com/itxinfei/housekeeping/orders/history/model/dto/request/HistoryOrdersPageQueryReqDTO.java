package com.itxinfei.housekeeping.orders.history.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;

import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDateTime;



@Schema(description = "历史订单分页查询模型")

@Data

public class HistoryOrdersPageQueryReqDTO extends PageQueryDTO {

    @Schema(description = "订单编号")

    private Long id;

    @Schema(description = "时间查询下限")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime minSortTime;

    @Schema(description = "时间查询上限")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime maxSortTime;

    @Schema(description = "订单状态,500：订单完成,600：已取消，700：已关闭(即已退款)")

    private Integer ordersStatus;

    @Schema(description = "服务人员手机号")

    private String serveProviderStaffPhone;

    @Schema(description = "支付状态,2:未支付，4：已支付")

    private Integer payStatus;

    @Schema(description = "退款状态，2:退款成功，3：退款失败")

    private Integer refundStatus;



}

