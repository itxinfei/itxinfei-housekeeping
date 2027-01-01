package com.itxinfei.housekeeping.api.trade.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 程序执行结果

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/7 15:41

 **/

@Data

@NoArgsConstructor

@AllArgsConstructor

public class ExecutionResultResDTO {



    /**

     * 支付服务退款单号

     */

    @Schema(description = "退款单号")

    private Long refundNo;



    /**

     * 第三方支付的退款单号

     */

    @Schema(description = "第三方支付的退款单号")

    private String refundId;



    /**

     * 退款状态，1：退款中，2：退款成功，3：退款失败

     */

    @Schema(description = "退款状态 0:发起退款 1：退款中，2：退款成功，3：退款失败")

    private Integer refundStatus;

}

