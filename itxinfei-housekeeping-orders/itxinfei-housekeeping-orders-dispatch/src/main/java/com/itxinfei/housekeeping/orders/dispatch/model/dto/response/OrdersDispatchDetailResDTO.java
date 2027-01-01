package com.itxinfei.housekeeping.orders.dispatch.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * @author itxinfei（心飞为你飞）

 */

@Schema(description = "派单详情")

@Data

public class OrdersDispatchDetailResDTO {



    @Schema(description = "服务信息")

    private ServeInfo serveInfo;

    @Schema(description = "客户信息")

    private CustomerInfo customerInfo;

    @Schema(description = "订单信息")

    private OrdersInfo ordersInfo;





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

        @Schema(description = "服务费用", requiredMode = Schema.RequiredMode.REQUIRED)

        private BigDecimal serveFee;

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



        @Schema(description = "服务单单编号", requiredMode = Schema.RequiredMode.REQUIRED)

        private Long ordersId;

        @Schema(description = "服务开始时间", requiredMode = Schema.RequiredMode.REQUIRED)

        private LocalDateTime serveStartTime;

    }



}

