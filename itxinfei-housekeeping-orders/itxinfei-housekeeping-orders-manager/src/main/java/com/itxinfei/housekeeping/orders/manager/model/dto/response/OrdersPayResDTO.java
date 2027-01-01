package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * 订单支付响应体

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/4 10:00

 **/

@Data

@Schema(description = "订单支付响应体")

public class OrdersPayResDTO {



    @Schema(description = "二维码base64数据")

    private String qrCode;

    @Schema(description = "JSAPI 预支付编号 prepay_id")

    private String placeOrderMsg;

    @Schema(description = "JSAPI 小程序调起支付参数（JSON，含 timeStamp/nonceStr/packages/paySign）")

    private String placeOrderJson;

    @Schema(description = "业务系统订单号")

    private Long productOrderNo;

    @Schema(description = "交易系统订单号【对于三方来说：商户订单】")

    private Long tradingOrderNo;

    @Schema(description = "支付渠道【支付宝、微信、现金、免单挂账】")

    private String tradingChannel;

    @Schema(description = "支付状态：2 待支付 / 4 支付成功 / -1 查询失败（trade 不可用，需稍后重试）")
    private int payStatus;

}

