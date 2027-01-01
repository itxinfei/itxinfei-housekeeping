package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 异常订单池条目
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "异常订单池条目")
public class ExceptionOrderResDTO {

    @Schema(description = "订单id")
    private Long id;

    @Schema(description = "服务项id")
    private Long serveItemId;

    @Schema(description = "服务项名称")
    private String serveItemName;

    @Schema(description = "服务项图片")
    private String serveItemImg;

    @Schema(description = "联系人姓名")
    private String contactsName;

    @Schema(description = "联系人手机号")
    private String contactsPhone;

    @Schema(description = "实际支付金额")
    private BigDecimal realPayAmount;

    @Schema(description = "购买数量")
    private Integer purNum;

    @Schema(description = "服务开始时间")
    private LocalDateTime serveStartTime;

    @Schema(description = "服务地址")
    private String serveAddress;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "订单状态，100：派单中 200：待服务 300：服务中 500：已完成 600：已取消 700：已关闭")
    private Integer ordersStatus;

    @Schema(description = "支付状态，0：待支付，1：支付成功")
    private Integer payStatus;

    @Schema(description = "退款状态，0：发起退款，1：退款中，2：退款成功，3：退款失败")
    private Integer refundStatus;

    @Schema(description = "转人工时间（派单池更新时间）")
    private LocalDateTime transferManualTime;
}
