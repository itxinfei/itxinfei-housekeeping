package com.itxinfei.housekeeping.trade.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 交易单状态响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 10:41

 **/

@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "交易单状态响应数据")

public class TradingStateResDTO {



    @Schema(description = "交易单状态，2：付款中，4：已结算")

    private Integer tradingState;

}

