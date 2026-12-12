package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "短信验证码下发接口")

public class SmsCodeSendReqDTO {

    @Schema(description = "下发手机号码", requiredMode = Schema.RequiredMode.REQUIRED)

    private String phone;

    @Schema(description = "业务类型，1：机构注册，2：机构忘记密码,3:服务人员登录")

    private String bussinessType;

}

