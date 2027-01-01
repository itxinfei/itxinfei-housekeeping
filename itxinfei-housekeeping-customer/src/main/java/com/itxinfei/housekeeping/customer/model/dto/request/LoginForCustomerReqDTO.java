package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "微信小程序登录模型")

public class LoginForCustomerReqDTO {

    /**

     * 微信授权code

     */

    @Schema(description = "微信授权code", requiredMode = Schema.RequiredMode.REQUIRED)

    private String code;



    /**

     * 昵称

     */

    @Schema(description = "昵称")

    private String nickname;



    /**

     * 头像

     */

    @Schema(description = "头像")

    private String avatar;

}

