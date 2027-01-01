package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;





/**

 * 服务类型新增更新

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/3 14:43

 **/

@Data

@Schema(description = "服务类型新增更新")

public class ServeTypeUpsertReqDTO {

    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 服务类型图标

     */

    @Schema(description = "服务类型图标", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveTypeIcon;



    /**

     * 服务类型图片

     */

    @Schema(description = "服务类型图片", requiredMode = Schema.RequiredMode.REQUIRED)

    private String img;



    /**

     * 排序字段

     */

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer sortNum;

}

