package com.itxinfei.housekeeping.foundations.controller.open;



import com.itxinfei.housekeeping.foundations.model.dto.request.LoginReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.LoginResDTO;

import com.itxinfei.housekeeping.foundations.service.ILoginService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("openLoginController")

@RequestMapping("/open/login")

@Tag(name = "白名单接口 - 运营人员登录相关接口")

public class LoginController {



    @Resource

    private ILoginService loginService;



    @PostMapping

    @Operation(summary = "运营人员登录")

    public LoginResDTO login(@RequestBody LoginReqDTO loginReqDTO) {

        String token = loginService.login(loginReqDTO);

        return new LoginResDTO(token);

    }

}

