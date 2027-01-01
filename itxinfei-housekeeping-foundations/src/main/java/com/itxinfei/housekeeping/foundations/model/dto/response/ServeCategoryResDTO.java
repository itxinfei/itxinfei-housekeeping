package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.util.List;



/**

 * 首页服务图标

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/7 14:50

 **/

@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "首页服务图标")

public class ServeCategoryResDTO {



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

     * 服务类型图标

     */

    @Schema(description = "服务类型图标")

    private String serveTypeIcon;

    private String cityCode;



    /**

     * 服务类型排序字段

     */

    @Schema(description = "服务类型排序字段")

    private Integer serveTypeSortNum;



    /**

     * 服务项图标列表

     */

    @Schema(description = "服务项图标列表")

    private List<ServeSimpleResDTO> serveResDTOList;

}

