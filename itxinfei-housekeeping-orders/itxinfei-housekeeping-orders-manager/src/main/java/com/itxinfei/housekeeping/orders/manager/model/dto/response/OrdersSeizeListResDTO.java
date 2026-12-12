package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import com.fasterxml.jackson.annotation.JsonFormat;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.io.Serializable;

import java.math.BigDecimal;

import java.time.LocalDateTime;

import java.util.List;



@Data

@Schema(description = "抢单列表")

@NoArgsConstructor

@AllArgsConstructor

public class OrdersSeizeListResDTO implements Serializable {



    @Schema(description = "抢单列表")

    private List<OrdersSeize> ordersSeizes;



    @Data

    public static class OrdersSeize implements Serializable{

        /**

         * 订单id

         */

        @Schema(description = "订单id", requiredMode = Schema.RequiredMode.REQUIRED)

        private Long id;



        /**

         * 服务名称

         */

        @Schema(description = "服务项名称", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveItemName;



        @Schema(description = "服务分类id", requiredMode = Schema.RequiredMode.REQUIRED)

        private Long serveTypeId;



        /**

         * 服务分类名称

         */

        @Schema(description = "服务类型名称", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveTypeName;



        /**

         * 服务地址

         */

        @Schema(description = "服务地址", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveAddress;



        /**

         * 服务项目图片

         */

        @Schema(description = "服务图片", requiredMode = Schema.RequiredMode.REQUIRED)

        private String serveItemImg;



        /**

         * 收益

         */

        @Schema(description = "服务费", requiredMode = Schema.RequiredMode.REQUIRED)

        private BigDecimal serveFee;



        /**

         * 服务开始时间

         */

        @Schema(description = "服务开始时间", requiredMode = Schema.RequiredMode.REQUIRED)

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")

        @JsonSerialize(using = LocalDateTimeSerializer.class)

        private LocalDateTime serveStartTime;



        /**

         * 开始派单时间

         */

        @Schema(description = "服务开始派单时间", requiredMode = Schema.RequiredMode.REQUIRED)

        private LocalDateTime startDispatchTime;





        /**

         * 服务数量

         */

        @Schema(description = "服务数量", requiredMode = Schema.RequiredMode.REQUIRED)

        private Integer purNum;



    }

}

