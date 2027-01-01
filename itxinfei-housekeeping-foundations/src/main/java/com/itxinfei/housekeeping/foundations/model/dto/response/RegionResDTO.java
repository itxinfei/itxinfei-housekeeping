package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 区域响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Schema(description = "区域响应值")

public class RegionResDTO {

    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;



    /**

     * 区域名称

     */

    @Schema(description = "区域名称")

    private String name;



    /**

     * 负责人名称

     */

    @Schema(description = "负责人名称")

    private String managerName;



    /**

     * 负责人电话

     */

    @Schema(description = "负责人电话")

    private String managerPhone;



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



    /**

     * 活动状态，0：草稿，1：禁用，:2：启用

     */

    @Schema(description = "活动状态，0：草稿，1：禁用，:2：启用")

    private Integer activeStatus;

}

