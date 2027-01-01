package com.itxinfei.housekeeping.publics.controller.inner;



import com.itxinfei.housekeeping.api.publics.WechatApi;

import com.itxinfei.housekeeping.api.publics.dto.response.OpenIdResDTO;

import com.itxinfei.housekeeping.api.publics.dto.response.PhoneResDTO;

import com.itxinfei.housekeeping.thirdparty.core.wechat.WechatService;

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

 * 微信服务

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/8/23 19:31

 **/

@RestController

@RequestMapping("/inner/wechat")

@Tag(name = "内部接口 - 微信服务相关接口")

public class InnerWechatController implements WechatApi {



    @Resource

    private WechatService wechatService;



    @Override

    @GetMapping("/getOpenId")

    @Operation(summary = "获取openId")

    @Parameters({@Parameter(name = "code", description = "登录凭证", required = true)})

    public OpenIdResDTO getOpenId(@RequestParam("code") String code) {

        String openId = wechatService.getOpenid(code);

        return new OpenIdResDTO(openId);

    }



    @Override

    @GetMapping("/getPhone")

    @Operation(summary = "获取手机号")

    @Parameters({@Parameter(name = "code", description = "手机号凭证", required = true)})

    public PhoneResDTO getPhone(@RequestParam("code") String code) {

        String phone = wechatService.getPhone(code);

        return new PhoneResDTO(phone);

    }

}

