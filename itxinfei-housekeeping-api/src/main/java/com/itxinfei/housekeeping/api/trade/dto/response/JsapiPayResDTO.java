package com.itxinfei.housekeeping.api.trade.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * JSAPI / 小程序支付响应模型（返回小程序端调起支付所需参数）
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
public class JsapiPayResDTO {

    @Schema(description = "业务系统订单号")
    private Long productOrderNo;

    @Schema(description = "交易系统订单号【对于三方来说：商户订单】")
    private Long tradingOrderNo;

    @Schema(description = "支付渠道")
    private String tradingChannel;

    @Schema(description = "统一下单返回信息，预支付编号")
    private String placeOrderMsg;

    @Schema(description = "统一下单返回信息json【小程序调起支付参数】")
    private String placeOrderJson;
}
