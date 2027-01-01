package com.itxinfei.housekeeping.orders.history.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;

import java.time.LocalDateTime;

import java.util.List;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务单详情明细")

public class HistoryOrdersServeDetailResDTO {

    @Schema(description = "服务单id")

    private Long id;

    @Schema(description = "服务单状态,0：待分配，1：待服务，2：服务中，3：服务完成，4：已取消，5：被退单", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer serveStatus;



    @Schema(description = "服务信息")

    private ServeInfo serveInfo;



    @Schema(description = "客户信息")

    private CustomerInfo customerInfo;



    @Schema(description = "订单信息")

    private OrdersInfo ordersInfo;



    @Schema(description = "退款信息")

    private RefundInfo refundInfo;



    @Schema(description = "取消信息")

    private CancelInfo cancelInfo;



    /**

     * 空值方法

     *

     * @return

     */

    public static HistoryOrdersServeDetailResDTO empty() {

        HistoryOrdersServeDetailResDTO historyOrdersServeDetailResDTO = new HistoryOrdersServeDetailResDTO();

        historyOrdersServeDetailResDTO.setServeInfo(new ServeInfo());

        historyOrdersServeDetailResDTO.setCustomerInfo(new CustomerInfo());

        historyOrdersServeDetailResDTO.setOrdersInfo(new OrdersInfo());

        historyOrdersServeDetailResDTO.setRefundInfo(new RefundInfo());

        historyOrdersServeDetailResDTO.setCancelInfo(new CancelInfo());

        return historyOrdersServeDetailResDTO;

    }



    //

//

    @Data

    @Schema(description = "取消详情")

    @NoArgsConstructor

    @AllArgsConstructor

    @Builder

    public static class CancelInfo {

        @Schema(description = "取消原因")

        private String cancelReason;

        @Schema(description = "取消时间")

        private LocalDateTime cancelTime;

    }



    @Data

    @Schema(description = "退款信息")

    public static class RefundInfo {

        @Schema(description = "退款时间")

        private LocalDateTime refundTime;

        @Schema(description = "退款原因")

        private String refundReason;

        @Schema(description = "退款金额")

        private BigDecimal refundAmount;

    }



    @Data

    @Schema(description = "服务信息")

    @NoArgsConstructor

    @AllArgsConstructor

    @Builder

    public static class ServeInfo {

        @Schema(description = "服务类型", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveTypeName;

        @Schema(description = "服务项名称", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveItemName;

        @Schema(description = "服务数量", requiredMode = Schema.RequiredMode.REQUIRED)

        private Integer serveNum;

        @Schema(description = "服务单位", requiredMode = Schema.RequiredMode.REQUIRED)

        private Integer unit;

        @Schema(description = "机构服务人", requiredMode = Schema.RequiredMode.REQUIRED)

        private String institutionStaffName;

        @Schema(description = "服务前照片列表")

        private List<String> serveBeforeImgs;

        @Schema(description = "服务前照片列表")

        private List<String> serveAfterImgs;

        @Schema(description = "服务开始说明")

        private String serveBeforeIllustrate;

        @Schema(description = "服务完成说明")

        private String serveAfterIllustrate;

        @Schema(description = "服务实际开始时间")

        private LocalDateTime realServeStartTime;

        @Schema(description = "服务实际完成时间")

        private LocalDateTime realServeEndTime;

        @Schema(description = "服务图片地址")

        private String serveItemImg;

    }





    @Data

    @Schema(description = "客户信息")

    @NoArgsConstructor

    @AllArgsConstructor

    @Builder

    public static class CustomerInfo {

        @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED)

        private String contactsName;

        @Schema(description = "联系人手机号", requiredMode = Schema.RequiredMode.REQUIRED)

        private String contactsPhone;

        @Schema(description = "服务地址", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveAddress;

    }





    @Data

    @Schema(description = "订单信息")

    @NoArgsConstructor

    @AllArgsConstructor

    @Builder

    public static class OrdersInfo {

        @Schema(description = "服务开始时间", requiredMode = Schema.RequiredMode.REQUIRED)

        private LocalDateTime serveStartTime;

        @Schema(description = "订单金额")

        private BigDecimal ordersAmount;

    }



}

