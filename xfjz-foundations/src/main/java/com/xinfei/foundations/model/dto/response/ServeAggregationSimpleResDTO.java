package com.xinfei.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.math.BigDecimal;



/**

 * 服务响应值

 *

 * @author itxinfei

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

