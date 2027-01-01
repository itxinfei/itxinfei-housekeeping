package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



/**

 * 服务技能目录响应结果

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 19:16

 **/

@Data

@Schema(description = "服务技能目录响应结果")

public class ServeSkillCategoryResDTO {

    /**

     * 服务类型d

     */

    @Schema(description = "服务类型id")

    private Long serveTypeId;



    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称")

    private String serveTypeName;



    /**

     * 下属服务技能数量

     */

    @Schema(description = "下属服务技能数量")

    private Integer count;



    /**

     * 服务技能项列表

     */

    @Schema(description = "服务技能项列表")

    private List<ServeSkillItemResDTO> serveSkillItemResDTOList;

}

