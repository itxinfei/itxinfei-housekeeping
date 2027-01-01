package com.itxinfei.housekeeping.trade.model.dto.request;



import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



import java.math.BigDecimal;



/**

 * jsapi提交支付请求对象

 *

 * @author itxinfei（心飞为你飞）

 * @version 1.0

 */

@Data

public class JsapiPayReqDTO {



    @Schema(description = "openId标识", requiredMode = Schema.RequiredMode.REQUIRED)

    private String openId;

    @Schema(description = "商户号", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long enterpriseId;

    @Schema(description = "业务系统应用标识", requiredMode = Schema.RequiredMode.REQUIRED)

    private String productAppId;

    @Schema(description = "业务系统订单号", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long productOrderNo;

    @Schema(description = "支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)

    private PayChannelEnum tradingChannel;

    @Schema(description = "交易金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal tradingAmount;

    @Schema(description = "备注，如：运费", requiredMode = Schema.RequiredMode.REQUIRED)

    private String memo;

}

