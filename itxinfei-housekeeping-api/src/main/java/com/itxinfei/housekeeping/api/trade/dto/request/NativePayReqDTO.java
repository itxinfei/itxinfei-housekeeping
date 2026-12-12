package com.itxinfei.housekeeping.api.trade.dto.request;



import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



import java.math.BigDecimal;



@Data

public class NativePayReqDTO {



    @Schema(description = "商户号", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long enterpriseId;

    @Schema(description = "业务系统标识", requiredMode = Schema.RequiredMode.REQUIRED)

    private String productAppId;

    @Schema(description = "业务系统订单号", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long productOrderNo;



    @Schema(description = "支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)

    private PayChannelEnum tradingChannel;



    @Schema(description = "交易金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal tradingAmount;



    @Schema(description = "备注，如：运费", requiredMode = Schema.RequiredMode.REQUIRED)

    private String memo;



    @Schema(description = "是否切换支付渠道", requiredMode = Schema.RequiredMode.REQUIRED)

    private boolean changeChannel=false;



}

