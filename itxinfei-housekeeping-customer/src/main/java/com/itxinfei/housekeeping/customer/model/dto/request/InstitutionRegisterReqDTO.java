package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "机构注册信息")

public class InstitutionRegisterReqDTO {

    @Schema(description = "机构注册手机号", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "注册手机号不能为空")

    private String phone;

    @Schema(description = "注册密码", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "密码输入格式错误，请重新输入")

    @Size(max = 16, min = 8, message = "密码输入格式错误，请重新输入")

    private String password;

    @Schema(description = "短信验证码", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "验证码错误，请重新输入")

    private String verifyCode;

}

