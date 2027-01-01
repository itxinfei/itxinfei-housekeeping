package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务技能项响应结果

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 19:16

 **/

@Data

@Schema(description = "服务技能项响应结果")

public class ServeSkillItemResDTO {

    /**

     * 服务项id

     */

    @Schema(description = "服务项id")

    private Long serveItemId;



    /**

     * 服务项名称

     */

    @Schema(description = "服务项名称")

    private String serveItemName;



    /**

     * 是否被选中

     */

    @Schema(description = "是否被选中")

    private Boolean isSelected;

}

