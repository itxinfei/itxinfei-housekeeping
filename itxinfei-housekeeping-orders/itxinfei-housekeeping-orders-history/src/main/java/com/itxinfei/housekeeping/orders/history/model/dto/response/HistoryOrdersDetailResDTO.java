package com.itxinfei.housekeeping.orders.history.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;

import java.time.LocalDateTime;

import java.util.List;

import java.util.UUID;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "历史订单详情信息")

public class HistoryOrdersDetailResDTO {



    @Schema(description = "状态流转")

    private List<OrdersProgress> ordersProgresses;



    @Schema(description = "订单信息")

    private OrderInfo orderInfo;



    @Schema(description = "支付信息")

    private PayInfo payInfo;



    @Schema(description = "服务信息")

    private ServeInfo serveInfo;



    @Schema(description = "退款信息")

    private RefundInfo refundInfo;



    @Schema(description = "订单取消理由")

    private CancelInfo cancelInfo;



    @Data

    @Schema(description = "订单信息模型")

    public static class OrderInfo {

        @Schema(description = "服务单id")

        private Long id;

        @Schema(description = "服务单状态,0：待分配，1：待服务，2：服务中，3：服务完成，4：已取消，5：被退单", requiredMode = Schema.RequiredMode.REQUIRED)

        private Integer ordersStatus;

        @Schema(description = "下单时间")

        private LocalDateTime placeOrderTime;

        @Schema(description = "服务类型名称")

        private String serveTypeName;

        @Schema(description = "服务项名称")

        private String serveItemName;

        @Schema(description = "服务图片地址")

        private String serveItemImg;

        @Schema(description = "客户电话")

        private String contactsPhone;

        @Schema(description = "客户名称")

        private String contactsName;

        @Schema(description = "预约时间")

        private LocalDateTime serveStartTime;

        @Schema(description = "服务地址")

        private String serveAddress;

        @Schema(description = "服务人员姓名")

        private String serveProviderStaffName;

        @Schema(description = "服务人员电话")

        private String serveProviderStaffPhone;

        @Schema(description = "服务人员类型")

        private Integer serveProviderType;

        @Schema(description = "购买数量")

        private Integer purNum;

        @Schema(description = "服务单位")

        private Integer unit;

        @Schema(description = "机构名称")

        private String institutionName;

        @Schema(description = "机构电话")

        private String institutionPhone;

        @Schema(description = "支付状态，0：待支付，1：支付成功，2：已关闭，3：退款成功")

        private Integer payStatus;

        @Schema(description = "单价")

        private BigDecimal price;

        @Schema(description = "实际支付金额")

        private BigDecimal realPayAmount;



    }



    @Schema(description = "支付记录模型")

    @Data

    public static class PayInfo {

        @Schema(description = "支付状态，1：支付成功，2：已关闭")

        private Integer payStatus;

        @Schema(description = "支付渠道，ALI_PAY：支付宝，WECHAT_PAY：微信")

        private String tradingChannel = "WECHAT_PAY";

        @Schema(description = "三方流水,微信支付订单号或支付宝订单号")

        private String thirdOrderId = UUID.randomUUID().toString();

        @Schema(description = "订单总金额")

        private BigDecimal totalAmount;

        @Schema(description = "实付金额")

        private BigDecimal realPayAmount;

    }



    @Schema(description = "服务信息模型")

    @Data

    public static class ServeInfo {

        @Schema(description = "服务实际开始时间")

        private LocalDateTime realServeStartTime;

        @Schema(description = "服务开始图片")

        private List<String> serveBeforeImgs;

        @Schema(description = "服务开始说明")

        private String serveBeforeIllustrate;



        @Schema(description = "服务完成图片")

        private List<String> serveAfterImgs;



        @Schema(description = "服务完成说明")

        private String serveAfterIllustrate;



        @Schema(description = "服务完成时间")

        private LocalDateTime realServeEndTime;



        @Schema(description = "服务人姓名")

        private String serverName;

    }



    @Schema(description = "退款信息模型")

    @Data

    public static class RefundInfo {

        @Schema(description = "退款状态：1:退款成功")

        private Integer refundStatus;

        @Schema(description = "退款人,退款人和取消人保持一致")

        private String cancelerName;

        @Schema(description = "退款理由和取消理由一致")

        private String cancelReason;

        @Schema(description = "支付渠道，ALI_PAY：支付宝，WECHAT_PAY：微信")

        private String tradingChannel = "WECHAT_PAY";

        @Schema(description = "退款三方流水,微信支付订单号或支付宝订单号")

        private String thirdRefundOrderId;

        @Schema(description = "退款金额，和实付金额保持一致")

        private BigDecimal realPayAmount;

        @Schema(description = "退款时间;和取消时间保持一致")

        private LocalDateTime cancelTime;

    }



    @Schema(description = "订单取消模型")

    @Data

    public static class CancelInfo {

        @Schema(description = "取消人")

        private String cancelerName;

        @Schema(description = "取消时间")

        private LocalDateTime cancelTime;

        @Schema(description = "取消理由")

        private String cancelReason;



    }



    @Data

    @Schema(description = "状态节点流转模型")

    @AllArgsConstructor

    public static class OrdersProgress {

        @Schema(description = "订单状态，100：已支付，200：派单完成500：订单完成，600：已取消or已退单")

        private Integer status;

        @Schema(description = "时间")

        private LocalDateTime dateTime;

    }







}

