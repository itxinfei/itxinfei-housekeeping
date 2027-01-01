package com.itxinfei.housekeeping.trade.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运营端退款记录条目（OP-REF-001）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端退款记录条目")
public class RefundRecordResDTO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "交易系统订单号")
    private Long tradingOrderNo;

    @Schema(description = "业务系统应用标识")
    private String productAppId;

    @Schema(description = "业务系统订单号")
    private Long productOrderNo;

    @Schema(description = "本次退款订单号")
    private Long refundNo;

    @Schema(description = "第三方退款单号")
    private String refundId;

    @Schema(description = "退款渠道")
    private String tradingChannel;

    @Schema(description = "退款状态码：0 发起退款，1 退款中，2 成功，3 失败")
    private Integer refundStatus;

    @Schema(description = "退款状态名称")
    private String refundStatusName;

    @Schema(description = "返回编码")
    private String refundCode;

    @Schema(description = "返回信息")
    private String refundMsg;

    @Schema(description = "备注")
    private String memo;

    @Schema(description = "本次退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "原订单金额")
    private BigDecimal total;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
