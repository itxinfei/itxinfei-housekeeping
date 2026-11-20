package com.xinfei.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务简略响应信息

 *

 * @author itxinfei

 * @create 2023/7/7 14:50

 **/

@Data

@Schema(description = "服务简略响应信息")

public class ServeSimpleResDTO {



    /**

     * 服务id

     */

    @Schema(description = "服务id")

    private Long id;



    /**

     * 服务项id

     */

    @Schema(description = "服务项id")

    private Long serveItemId;



    /**

     * 服务项名称

     */

    @Schema(description = "服务项名称")

    private String serveItemName;



    /**

     * 服务项图标

     */

    @Schema(description = "服务项图标")

    private String serveItemIcon;



    /**

     * 服务项排序字段

     */

    @Schema(description = "服务项排序字段")

    private Integer serveItemSortNum;

}

