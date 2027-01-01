package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务技能类型响应

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 17:39

 **/

@Data

@Schema(description = "服务技能类型响应")

public class ServeSkillTypeResDTO {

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

     * 服务类型下属技能数量

     */

    @Schema(description = "服务类型下属技能数量")

    private Integer count;

}

