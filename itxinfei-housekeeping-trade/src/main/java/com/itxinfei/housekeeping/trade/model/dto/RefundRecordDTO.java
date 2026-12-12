package com.itxinfei.housekeeping.trade.model.dto;



import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * @Description：

 */

@Data

@Builder

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "退款对象")

public class RefundRecordDTO {



    @Schema(description = "主键")

    private Long id;

    @Schema(description = "交易系统订单号【对于三方来说：商户订单】")

    private Long tradingOrderNo;

    @Schema(description = "业务系统应用标识")

    private String productAppId;

    @Schema(description = "业务系统订单号")

    private Long productOrderNo;

    @Schema(description = "本次退款订单号")

    private String refundNo;

    @Schema(description = "商户号")

    private Long enterpriseId;

    @Schema(description = "退款渠道【支付宝、微信、现金】")

    private String tradingChannel;

    @Schema(description = "退款状态")

    private RefundStatusEnum refundStatus;

    @Schema(description = "返回编码")

    private String refundCode;

    @Schema(description = "返回信息")

    private String refundMsg;

    @Schema(description = "备注【订单门店，桌台信息】")

    private String memo;

    @Schema(description = "原订单金额")

    private BigDecimal total;

    @Schema(description = "创建时间")

    protected LocalDateTime created;

    @Schema(description = "更新时间")

    protected LocalDateTime updated;



}

