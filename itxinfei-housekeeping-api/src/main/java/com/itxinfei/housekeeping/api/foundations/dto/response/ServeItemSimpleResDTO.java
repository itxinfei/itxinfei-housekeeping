package com.itxinfei.housekeeping.api.foundations.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务项简略响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 11:53

 **/

@Data

@Schema(description = "服务项简略响应值")

public class ServeItemSimpleResDTO {



    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 服务名称

     */

    @Schema(description = "服务名称")

    private String name;

}

