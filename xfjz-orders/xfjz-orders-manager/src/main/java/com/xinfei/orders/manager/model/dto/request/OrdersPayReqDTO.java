package com.xinfei.orders.manager.model.dto.request;



import com.xinfei.api.trade.enums.PayChannelEnum;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * 订单支付请求体

 *

 * @author itxinfei

 * @create 2023/9/4 10:00

 **/

@Data

@Schema(description = "订单支付请求体")

public class OrdersPayReqDTO {

    @Schema(description = "支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "支付渠道不能为空")

    private PayChannelEnum tradingChannel;

}

