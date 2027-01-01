package com.itxinfei.housekeeping.publics.controller.outer;



import com.itxinfei.housekeeping.publics.model.dto.request.SmsCodeSendReqDTO;

import com.itxinfei.housekeeping.publics.service.ISmsCodeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 验证码

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/24 09:48

 **/

@RestController

@RequestMapping("/sms-code")

@Tag(name = "验证码相关接口")

public class SmsCodeController {

    @Resource

    private ISmsCodeService smsCodeService;



    @PostMapping("/send")

    @Operation(summary = "发送短信验证码")

    public void smsCodeSend(@RequestBody SmsCodeSendReqDTO smsCodeSendReqDTO) {

        smsCodeService.smsCodeSend(smsCodeSendReqDTO);

    }

}

