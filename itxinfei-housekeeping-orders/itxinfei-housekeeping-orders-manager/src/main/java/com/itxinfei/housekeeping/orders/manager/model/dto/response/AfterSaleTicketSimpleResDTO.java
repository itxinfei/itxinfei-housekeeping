package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 售后工单列表项 / 创建结果
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "售后工单简要信息")
public class AfterSaleTicketSimpleResDTO {

    @Schema(description = "工单id")
    private Long id;

    @Schema(description = "工单号")
    private String ticketNo;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "订单业务编码")
    private String ordersCode;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "类型描述")
    private String typeDesc;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "重做单id（仅不满意重做返回，免支付的 0 元订单）")
    private Long redoOrdersId;
}
