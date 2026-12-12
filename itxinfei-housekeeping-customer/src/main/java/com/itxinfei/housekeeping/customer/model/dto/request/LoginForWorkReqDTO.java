package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Schema(description = "运营人员登录模型")

@Data

public class LoginForWorkReqDTO {



    /**

     * 运营人员账号

     */

    @Schema(description = "服务人员账号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String phone;

    /**

     * 登录密码

     */

    @Schema(description = "登录密码,机构用户必填")

    private String password;



    @Schema(description = "验证码，普通服务人员必填")

    private String veriryCode;



    /**

     * 登录用户类型

     */

    @Schema(description = "服务人员类型,2.普通服务人员，3：机构用户")

    private Integer userType;

}

