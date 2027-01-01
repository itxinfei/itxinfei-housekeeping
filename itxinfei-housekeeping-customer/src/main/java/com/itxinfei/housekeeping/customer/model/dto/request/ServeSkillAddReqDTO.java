package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * 服务技能新增请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 14:27

 **/

@Data

@Schema(description = "服务技能新增请求")

public class ServeSkillAddReqDTO {



    /**

     * 服务类型id

     */

    @NotNull(message = "服务类型id不能为空")

    @Schema(description = "服务类型id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long serveTypeId;



    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveTypeName;



    /**

     * 服务项id

     */

    @NotNull(message = "服务项id不能为空")

    @Schema(description = "服务项id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long serveItemId;



    /**

     * 服务项名称

     */

    @Schema(description = "服务项名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String serveItemName;

}

