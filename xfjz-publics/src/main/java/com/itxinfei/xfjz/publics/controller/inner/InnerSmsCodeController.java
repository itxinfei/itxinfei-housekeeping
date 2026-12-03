package com.itxinfei.xfjz.publics.controller.inner;



import com.itxinfei.xfjz.api.publics.SmsCodeApi;

import com.itxinfei.xfjz.api.publics.dto.response.BooleanResDTO;

import com.itxinfei.xfjz.common.enums.SmsBussinessTypeEnum;

import com.itxinfei.xfjz.publics.service.ISmsCodeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 验证码

 *

 * @author itxinfei

 * @create 2023/9/24 09:48

 **/

@RestController

@RequestMapping("/inner/sms-code")

@Tag(name = "内部接口 - 验证码相关接口")

public class InnerSmsCodeController implements SmsCodeApi {

    @Resource

    private ISmsCodeService smsCodeService;



    @Override

    @GetMapping("/verify")

    @Operation(summary = "校验短信验证码")

    @Parameters({@Parameter(name = "phone", description = "验证手机号", required = true), @Parameter(name = "bussinessType", description = "业务类型", required = true), @Parameter(name = "verifyCode", description = "验证码", required = true)})

    public BooleanResDTO verify(@RequestParam("phone") String phone,

                                @RequestParam("bussinessType") SmsBussinessTypeEnum bussinessType,

                                @RequestParam("verifyCode") String verifyCode) {

        return new BooleanResDTO(smsCodeService.verify(phone, bussinessType, verifyCode));

    }

}

