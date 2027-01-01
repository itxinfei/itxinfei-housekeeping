package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;



/**

 * 服务响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Builder

@NoArgsConstructor

@AllArgsConstructor

public class ServeAggregationSimpleResDTO {

    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 服务id

     */

    @Schema(description = "服务项id")

    private Long serveItemId;



    /**

     * 服务项名称

     */

    @Schema(description = "服务项名称")

    private String serveItemName;



    /**

     * 服务项图片

     */

    @Schema(description = "服务项图片")

    private String serveItemImg;



    /**
     * 服务单位
     */
    @Schema(description = "服务单位")
    private Integer unit;

    /**
     * 价格
     */
    @Schema(description = "价格")
    private BigDecimal price;

    /**
     * 每单上门费（007 方案：按单不按件，下单页金额明细需要）
     */
    @Schema(description = "每单上门费")
    private BigDecimal visitFee;

    /**
     * 售卖状态，2=上架
     */
    @Schema(description = "售卖状态，2=上架")
    private Integer saleStatus;



    /**

     * 服务详图

     */

    @Schema(description = "服务详图")

    private String detailImg;



    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;

}

