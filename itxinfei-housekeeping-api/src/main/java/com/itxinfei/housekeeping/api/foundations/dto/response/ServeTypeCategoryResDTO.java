package com.itxinfei.housekeeping.api.foundations.dto.response;



import com.itxinfei.housekeeping.api.foundations.dto.ServeItemSimpleDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



/**

 * 服务技能目录响应结果

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 19:16

 **/

@Data

@Schema(description = "服务技能目录响应结果")

public class ServeTypeCategoryResDTO {

    /**

     * 服务类型d

     */

    @Schema(description = "服务类型id")

    private Long serveTypeId;



    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称")

    private String serveTypeName;



    /**

     * 服务项列表

     */

    @Schema(description = "服务项列表")

    private List<ServeItemSimpleDTO> serveItemList;

}

