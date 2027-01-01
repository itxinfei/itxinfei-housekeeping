package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 服务分类响应信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/7 14:50

 **/

@Data

@Builder

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "服务分类响应信息")

public class ServeAggregationTypeSimpleResDTO {



    /**

     * 服务类型id

     */

    @Schema(description = "服务类型id")

    private Long serveTypeId;



    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称")

    private String serveTypeName;



    /**

     * 服务类型图片

     */

    @Schema(description = "服务类型图片")

    private String serveTypeImg;



    /**

     * 服务类型排序字段

     */

    @Schema(description = "服务类型排序字段")

    private Integer serveTypeSortNum;

}

