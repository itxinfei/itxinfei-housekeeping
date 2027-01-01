package com.itxinfei.housekeeping.foundations.controller.operation;





import com.itxinfei.housekeeping.foundations.model.dto.request.ConfigRegionSetReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ConfigRegionResDTO;

import com.itxinfei.housekeeping.foundations.service.IConfigRegionService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * <p>

 * 区域表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationConfigRegionController")

@RequestMapping("/operation/config-region")

@Tag(name = "运营端 - 区域配置相关接口")

public class ConfigRegionController {

    @Resource

    private IConfigRegionService configRegionService;



    @GetMapping("/{id}")

    @Operation(summary = "获取区域配置")

    @Parameter(name = "id", description = "区域id", required = true)

    public ConfigRegionResDTO queryById(@PathVariable(value = "id") Long id) {

        return configRegionService.queryById(id);

    }



    @PutMapping("/{id}")

    @Operation(summary = "区域配置设置")

    @Parameter(name = "id", description = "区域id", required = true)

    public void putById(@PathVariable(value = "id") Long id, @Validated @RequestBody ConfigRegionSetReqDTO configRegionSetReqDTO) {

        configRegionService.setConfigRegionById(id, configRegionSetReqDTO);

    }

}

