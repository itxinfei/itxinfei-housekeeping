package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 区域简略响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Schema(description = "区域简略响应值")

public class RegionSimpleResDTO {

    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 区域名称

     */

    @Schema(description = "区域名称")

    private String name;



    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;

}

