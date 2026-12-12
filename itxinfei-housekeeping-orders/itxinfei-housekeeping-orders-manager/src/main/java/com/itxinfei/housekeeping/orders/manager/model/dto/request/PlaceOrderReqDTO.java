package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;



@Schema(description = "下单请求信息")

@Data

public class PlaceOrderReqDTO {

    @Schema(description = "服务id", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "您还未选择服务")

    private Long serveId;



    @Schema(description = "预约地址id", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "您还未选择服务地址")

    private Long addressBookId;



    @Schema(description = "购买数量")

    private Integer purNum;



    @Schema(description = "预约时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime serveStartTime;



    @Schema(description = "优惠券id")

    private Long couponId;



    @Schema(description = "次卡/权益包id（与优惠券互斥，MK-CARD-001）")

    private Long passId;



    @Schema(description = "客户id（仅运营代客下单使用；C 端接口会强制清空，防止越权替他人下单）")

    private Long consumerUserId;

}

