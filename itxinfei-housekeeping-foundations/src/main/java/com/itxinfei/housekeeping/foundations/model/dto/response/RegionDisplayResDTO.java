package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 用户端-区域展示响应模型

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/8/28 15:54

 **/

@Data

@Builder

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "区域展示响应模型")

public class RegionDisplayResDTO {

    /**

     * 区域id

     */

    @Schema(description = "区域id")

    private Long id;



    /**

     * 区域编码

     */

    @Schema(description = "区域编码")

    private String cityCode;



    /**

     * 区域名称

     */

    @Schema(description = "区域名称")

    private String name;



    /**

     * 活动状态，0：草稿，1：禁用，:2：启用

     */

    @Schema(description = "活动状态，0：草稿，1：禁用，:2：启用")

    private Integer activeStatus;

}

