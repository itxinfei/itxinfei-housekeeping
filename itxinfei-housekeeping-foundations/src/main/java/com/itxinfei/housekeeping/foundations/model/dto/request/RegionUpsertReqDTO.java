package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 区域新增更新

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/3 14:43

 **/

@Data

@Schema(description = "区域新增更新")

public class RegionUpsertReqDTO {



    /**

     * 城市编码

     */

    @Schema(description = "城市编码", requiredMode = Schema.RequiredMode.REQUIRED)

    private String cityCode;



    /**

     * 区域名称

     */

    @Schema(description = "区域名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 负责人名称

     */

    @Schema(description = "负责人名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String managerName;



    /**

     * 负责人电话

     */

    @Schema(description = "负责人电话", requiredMode = Schema.RequiredMode.REQUIRED)

    private String managerPhone;

}

