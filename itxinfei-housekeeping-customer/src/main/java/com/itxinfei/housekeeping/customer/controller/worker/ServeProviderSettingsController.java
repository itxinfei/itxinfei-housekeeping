package com.itxinfei.housekeeping.customer.controller.worker;



import com.itxinfei.housekeeping.customer.model.dto.request.ServePickUpReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.ServeScopeSetReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderSettingsGetResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeSettingsStatusResDTO;

import com.itxinfei.housekeeping.customer.service.IServeProviderSettingsService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */



@RestController("workerServeProviderSettingsController")

@RequestMapping("/worker/serve-settings")

@Tag(name = "服务端 - 服务设置相关接口")

public class ServeProviderSettingsController {



    @Resource

    private IServeProviderSettingsService serveProviderSettingsService;



    @PutMapping("/serve-scope")

    @Operation(summary = "服务范围设置")

    public void setServeScope(@RequestBody @Validated ServeScopeSetReqDTO serveScopeSetReqDTO) {

        serveProviderSettingsService.setServeScope(serveScopeSetReqDTO);

    }



    @GetMapping

    @Operation(summary = "获取设置")

    public ServeProviderSettingsGetResDTO getServeScope() {

        return serveProviderSettingsService.getServeScope();

    }



    @PutMapping("/pick-up")

    @Operation(summary = "接单设置")

    public void setPickUp(@RequestBody ServePickUpReqDTO servePickUpReqDTO) {

//        serveProviderSettingsService.setPickUp(servePickUpReqDTO);

        serveProviderSettingsService.setPickUp(UserContext.currentUserId(), servePickUpReqDTO.getCanPickUp());

    }



    @GetMapping("/status")

    @Operation(summary = "获取所有设置状态")

    public ServeSettingsStatusResDTO getStatus() {

        return serveProviderSettingsService.getSettingStatus();

    }

}

