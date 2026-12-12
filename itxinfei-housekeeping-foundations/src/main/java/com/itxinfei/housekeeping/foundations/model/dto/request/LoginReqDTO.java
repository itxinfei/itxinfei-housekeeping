package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Schema(description = "运营人员登录模型")

@Data

public class LoginReqDTO {



    /**

     * 运营人员账号

     */

    @Schema(description = "运营人员账号")

    private String username;

    /**

     * 登录密码

     */

    @Schema(description = "登录密码")

    private String password;

}

