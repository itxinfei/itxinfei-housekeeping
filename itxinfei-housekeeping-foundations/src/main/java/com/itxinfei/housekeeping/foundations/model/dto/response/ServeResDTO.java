package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * 服务响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Schema(description = "服务响应值")

public class ServeResDTO {

    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 售卖状态，0：草稿，1下架，2上架

     */

    @Schema(description = "售卖状态，0：草稿，1下架，2上架")

    private Integer saleStatus;



    /**

     * 服务id

     */

    @Schema(description = "服务项id")

    private Long serveItemId;



    /**

     * 服务名称

     */

    @Schema(description = "服务项名称")

    private String serveItemName;



    /**

     * 服务类型id

     */

    @Schema(description = "服务类型id")

    private Long serveTypeId;



    /**

     * 服务名称

     */

    @Schema(description = "服务类型名称")

    private String serveTypeName;



    /**

     * 区域id

     */

    @Schema(description = "区域id")

    private Long regionId;



    /**

     * 参考价格

     */

    @Schema(description = "参考价格")

    private BigDecimal referencePrice;



    /**

     * 价格

     */

    @Schema(description = "价格")

    private BigDecimal price;



    /**

     * 是否为热门，0非热门，1热门

     */

    @Schema(description = "是否为热门，0非热门，1热门")

    private Integer isHot;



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

