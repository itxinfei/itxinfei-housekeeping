package com.xinfei.customer.controller.consumer;



import com.xinfei.customer.service.ICommonUserService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 普通用户相关接口

 *

 * @author itxinfei

 * @create 2023/7/7 19:34

 **/

@RestController("consumerCommonUserController")

@RequestMapping("/consumer/common-user")

@Tag(name = "用户端 - 普通用户相关接口")

public class CommonUserController {

    @Resource

    private ICommonUserService commonUserService;



    @PutMapping

    @Operation(summary = "更新用户手机号")

    @Parameters({@Parameter(name = "phoneCode", description = "微信手机号授权码", required = true)})

    public void update(@RequestParam("phoneCode") String phoneCode) {

        commonUserService.updatePhone(phoneCode);

    }



}

