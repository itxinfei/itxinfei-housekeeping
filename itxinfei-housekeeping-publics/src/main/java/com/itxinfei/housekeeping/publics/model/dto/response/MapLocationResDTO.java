package com.itxinfei.housekeeping.publics.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 地图定位响应信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/10 10:04

 **/

@Data

@Schema(description = "地图定位响应信息")

public class MapLocationResDTO {



    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;



    /**

     * 省

     */

    @Schema(description = "省")

    private String province;



    /**

     * 市

     */

    @Schema(description = "市")

    private String city;



    /**

     * 区

     */

    @Schema(description = "区")

    private String district;



    /**

     * 详细地址

     */

    @Schema(description = "详细地址")

    private String fullAddress;

}

