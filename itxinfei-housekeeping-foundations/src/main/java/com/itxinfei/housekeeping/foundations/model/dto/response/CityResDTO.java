package com.itxinfei.housekeeping.foundations.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 城市响应信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/12 10:12

 **/

@Data

@Schema(description = "城市响应信息")

public class CityResDTO {

    /**

     * 城市名称

     */

    @Schema(description = "城市名称")

    private String cityName;



    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;

}

