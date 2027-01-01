package com.itxinfei.housekeeping.customer.controller.open;



import com.itxinfei.housekeeping.common.constants.UserType;

import com.itxinfei.housekeeping.customer.model.dto.request.LoginForCustomerReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.LoginForWorkReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.LoginResDTO;

import com.itxinfei.housekeeping.customer.service.ILoginService;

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

@Tag(name = "白名单接口 - 客户登录相关接口")

public class LoginController {



    @Resource

    private ILoginService loginService;



    @PostMapping("/worker")

    @Operation(summary = "服务人员/机构人员登录接口")

    public LoginResDTO loginForWorker(@RequestBody LoginForWorkReqDTO loginForWorkReqDTO) {



        if(UserType.INSTITUTION == loginForWorkReqDTO.getUserType()){

            return loginService.loginForPassword(loginForWorkReqDTO);

        }else{

            return loginService.loginForVerify(loginForWorkReqDTO);

        }



    }



    /**

     * c端用户登录接口

     */

    @PostMapping("/common/user")

    @Operation(summary = "c端用户登录接口")

    public LoginResDTO loginForCommonUser(@RequestBody LoginForCustomerReqDTO loginForCustomerReqDTO) {

        return loginService.loginForCommonUser(loginForCustomerReqDTO);

    }



}

