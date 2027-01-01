package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;



/**

 * 服务项新增更新

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/3 14:43

 **/

@Data

@Schema(description = "服务项新增更新")

public class ServeItemUpsertReqDTO {



    /**

     * 服务类型id

     */

    @Schema(description = "服务类型id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long serveTypeId;



    /**

     * 服务名称

     */

    @Schema(description = "服务名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 服务图标

     */

    @Schema(description = "服务图标", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveItemIcon;



    /**

     * 服务图片

     */

    @Schema(description = "服务图片", requiredMode = Schema.RequiredMode.REQUIRED)

    private String img;



    /**

     * 服务单位

     */

    @Schema(description = "服务单位", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer unit;



    /**

     * 服务描述

     */

    @Schema(description = "服务描述", requiredMode = Schema.RequiredMode.REQUIRED)

    private String description;



    /**

     * 服务详图

     */

    @Schema(description = "服务详图", requiredMode = Schema.RequiredMode.REQUIRED)

    private String detailImg;



    /**

     * 参考价格

     */

    @Schema(description = "参考价格", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal referencePrice;



    /**

     * 排序字段

     */

    @Schema(description = "排序字段", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer sortNum;

}

