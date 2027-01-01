package com.itxinfei.housekeeping.api.customer.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务人员/机构更新状态请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 21:34

 **/

@Data

@Schema(description = "服务人员/机构更新状态请求")

public class ServerProviderUpdateStatusReqDTO {

    /**

     * 服务人员/机构id

     */

    @Schema(description = "服务人员/机构id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long id;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer status;



    /**

     * 账号冻结原因

     */

    @Schema(description = "账号冻结原因")

    private String accountLockReason;

}

