package com.itxinfei.housekeeping.api.customer.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 更新用户请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/17 17:10

 **/

@Data

@Schema(description = "更新用户请求")

public class CommonUserUpdateReqDTO {

    /**

     * 用户id

     */

    @Schema(description = "用户id")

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

