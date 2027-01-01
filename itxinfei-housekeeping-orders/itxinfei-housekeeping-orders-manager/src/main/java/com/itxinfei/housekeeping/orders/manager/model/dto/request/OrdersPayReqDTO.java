package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * 订单支付请求体

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/4 10:00

 **/

@Data

@Schema(description = "订单支付请求体")

public class OrdersPayReqDTO {

    @Schema(description = "支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "支付渠道不能为空")

    private PayChannelEnum tradingChannel;

    @Schema(description = "微信 openId，JSAPI/小程序支付下单透传（Native 扫码可不传）")

    private String openId;

    @Schema(description = "支付场景：JSAPI=小程序内调起；NATIVE 或留空=扫码。留空时按是否带 openId 推断")

    private String payScene;

}

