package com.itxinfei.housekeeping.api.foundations.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * 服务项响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Schema(description = "服务项响应值")

public class ServeItemResDTO {



    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 服务编码

     */

    @Schema(description = "服务编码")

    private String code;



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

     * 服务名称

     */

    @Schema(description = "服务名称")

    private String name;



    /**

     * 服务图标

     */

    @Schema(description = "服务图标")

    private String serveItemIcon;



    /**

     * 服务图片

     */

    @Schema(description = "服务图片")

    private String img;



    /**

     * 服务单位

     */

    @Schema(description = "服务单位")

    private Integer unit;



    /**

     * 服务描述

     */

    @Schema(description = "服务描述")

    private String description;



    /**

     * 服务详图

     */

    @Schema(description = "服务详图")

    private String detailImg;



    /**

     * 参考价格

     */

    @Schema(description = "参考价格")

    private BigDecimal referencePrice;



    /**

     * 排序字段

     */

    @Schema(description = "排序字段")

    private Integer sortNum;



    /**

     * 活动状态，0：草稿，1禁用，2启用

     */

    @Schema(description = "活动状态，0：草稿，1禁用，2启用")

    private Integer activeStatus;



    /**

     * 创建时间

     */

    @Schema(description = "创建时间")

    private LocalDateTime createTime;



    /**

     * 更新时间

     */

    @Schema(description = "更新时间")

    private LocalDateTime updateTime;

}

