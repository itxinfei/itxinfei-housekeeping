package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 用户提交举报信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/6/2 15:47

 **/

@Data

@Schema(description = "用户提交举报信息")

public class AuditReqDTO {

    /**

     * 对象类型id

     */

    @Schema(description = "审核id", requiredMode = Schema.RequiredMode.REQUIRED)

    private String targetTypeId;



    /**

     * 业务类型。1：评价，3回复

     */

    @Schema(description = "业务类型。1：评价，3回复", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer bizType = 1;



    /**

     * 业务id，评价/回复id

     */

    @Schema(description = "业务id，评价/回复id", requiredMode = Schema.RequiredMode.REQUIRED)

    private String bizId;



    /**

     * 审核原因

     */

    @Schema(description = "审核原因", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer reason;

}