package com.itxinfei.housekeeping.customer.controller.worker;



import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderInfoResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderSettingsGetResDTO;

import com.itxinfei.housekeeping.customer.service.IServeProviderService;

import com.itxinfei.housekeeping.customer.service.IServeProviderSettingsService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */



@RestController("workerServeProviderController")

@RequestMapping("/worker/serve-provider")

@Tag(name = "服务端 - 服务人员相关接口")

public class ServeProviderController {



    @Resource

    private IServeProviderService serveProviderService;



    @GetMapping("/currentUserInfo")

    @Operation(summary = "获取当前用户信息")

    public ServeProviderInfoResDTO currentUserInfo() {

        return serveProviderService.currentUserInfo();

    }

}

