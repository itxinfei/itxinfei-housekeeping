package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 城市编码响应信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/10 10:04

 **/

@Data

@Schema(description = "城市编码响应信息")

public class CityCodeResDTO {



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

