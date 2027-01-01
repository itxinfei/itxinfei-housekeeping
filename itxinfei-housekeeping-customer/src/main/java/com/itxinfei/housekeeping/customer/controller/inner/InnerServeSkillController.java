package com.itxinfei.housekeeping.customer.controller.inner;



import com.itxinfei.housekeeping.api.customer.ServeSkillApi;

import com.itxinfei.housekeeping.customer.service.IServeSkillService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * 内部接口-服务技能相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/25 10:36

 **/

@RestController

@RequestMapping("/inner/serve-skill")

@Tag(name = "内部接口 - 服务技能相关接口")

public class InnerServeSkillController implements ServeSkillApi {

    @Resource

    private IServeSkillService serveSkillService;



    @Override

    @GetMapping("/queryServeSkillListByServeProvider")

    @Operation(summary = "查询服务者的服务技能")

    public List<Long> queryServeSkillListByServeProvider(@RequestParam("providerId") Long providerId,

                                    @RequestParam("providerType") Integer providerType,

                                    @RequestParam("cityCode") String cityCode) {

        return serveSkillService.queryServeSkillListByServeProvider(providerId, providerType, cityCode);

    }

}

