package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



@Data

@Schema(description = "机构密码重置接口")

public class InstitutionResetPasswordReqDTO {

    @Schema(description = "新密码", requiredMode = Schema.RequiredMode.REQUIRED)

    private String password;



    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String phone;



    @Schema(description = "短信验证码", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "验证码错误，请重新输入")

    private String verifyCode;



}

