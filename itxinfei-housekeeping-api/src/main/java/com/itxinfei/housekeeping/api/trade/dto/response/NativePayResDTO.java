package com.itxinfei.housekeeping.api.trade.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



/**

 * 扫码支付响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @version 1.0

 */

@Data

public class NativePayResDTO {



    @Schema(description = "二维码base64数据")

    private String qrCode;

    @Schema(description = "业务系统订单号")

    private Long productOrderNo;

    @Schema(description = "交易系统订单号【对于三方来说：商户订单】")

    private Long tradingOrderNo;

    @Schema(description = "支付渠道【支付宝、微信、现金、免单挂账】")

    private String tradingChannel;



}

