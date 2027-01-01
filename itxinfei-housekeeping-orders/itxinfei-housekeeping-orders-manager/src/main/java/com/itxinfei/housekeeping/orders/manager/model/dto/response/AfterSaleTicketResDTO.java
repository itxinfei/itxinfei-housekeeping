package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 售后工单详情
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "售后工单详情")
public class AfterSaleTicketResDTO {

    @Schema(description = "工单id")
    private Long id;

    @Schema(description = "工单号")
    private String ticketNo;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "订单编码")
    private String ordersCode;

    @Schema(description = "服务单id")
    private Long ordersServeId;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "类型描述")
    private String typeDesc;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "优先级，0普通 1紧急 2重大")
    private Integer priority;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "问题描述")
    private String content;

    @Schema(description = "凭证图")
    private List<String> imageUrls;

    @Schema(description = "期望处理")
    private Integer expectType;

    @Schema(description = "受理人")
    private String handlerName;

    @Schema(description = "受理人回复")
    private String handlerNote;

    @Schema(description = "首次响应时间")
    private LocalDateTime firstResponseAt;

    @Schema(description = "结案结论")
    private Integer closeResult;

    @Schema(description = "补偿金额")
    private BigDecimal compensateAmount;

    @Schema(description = "退款单号")
    private String refundNo;

    @Schema(description = "走保险结案时的保单号/平台保障单号")
    private String insurancePolicyNo;

    @Schema(description = "结案时间")
    private LocalDateTime closedAt;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "是否可撤回（仅待受理可撤）")
    private Boolean cancelable;

    @Schema(description = "是否可补充（仅待客户补充可补）")
    private Boolean supplementable;
}
