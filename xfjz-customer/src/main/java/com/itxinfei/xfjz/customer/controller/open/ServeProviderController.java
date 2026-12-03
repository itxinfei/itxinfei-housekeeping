package com.itxinfei.xfjz.customer.controller.open;





import com.itxinfei.xfjz.customer.model.dto.request.InstitutionRegisterReqDTO;

import com.itxinfei.xfjz.customer.service.IServeProviderService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * <p>

 * 服务人员/机构表 前端控制器

 * </p>

 *

 * @author itxinfei

 * @since 2023-07-17

 */

@RestController("openServeProviderController")

@RequestMapping("/open/serve-provider")

@Tag(name = "白名单接口 - 服务人员或机构相关接口")

public class ServeProviderController {

    @Resource

    private IServeProviderService serveProviderService;



    @PostMapping("/institution/register")

    @Operation(summary = "机构注册接口")

    public void institutionRegister(@RequestBody InstitutionRegisterReqDTO institutionRegisterReqDTO) {

        serveProviderService.registerInstitution(institutionRegisterReqDTO);

    }

}

