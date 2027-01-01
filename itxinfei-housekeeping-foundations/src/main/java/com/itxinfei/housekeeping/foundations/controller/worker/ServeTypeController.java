package com.itxinfei.housekeeping.foundations.controller.worker;



import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeSimpleResDTO;

import com.itxinfei.housekeeping.foundations.service.IServeTypeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * 服务类型相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/26 14:16

 **/

@RestController("workerServeTypeController")

@RequestMapping("/worker/serve-type")

@Tag(name = "服务端 - 服务类型相关接口")

public class ServeTypeController {

    @Resource

    private IServeTypeService serveTypeService;



    @GetMapping("/queryServeTypeListByActiveStatus")

    @Operation(summary = "根据活动状态查询服务类型")

    @Parameters({@Parameter(name = "activeStatus", description = "活动状态，0：草稿，1：禁用，:2：启用")})

    public List<ServeTypeSimpleResDTO> queryServeTypeListByActiveStatus(@RequestParam(value = "activeStatus", required = false) Integer activeStatus) {

        return serveTypeService.queryServeTypeListByActiveStatus(activeStatus);

    }

}

