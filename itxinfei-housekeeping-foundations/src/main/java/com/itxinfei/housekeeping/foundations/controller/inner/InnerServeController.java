package com.itxinfei.housekeeping.foundations.controller.inner;



import com.itxinfei.housekeeping.api.foundations.ServeApi;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeAggregationResDTO;

import com.itxinfei.housekeeping.foundations.service.IServeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController

@RequestMapping("/inner/serve")

@Tag(name = "内部接口 - 服务相关接口")

public class InnerServeController implements ServeApi {

    @Resource

    private IServeService serveService;



    @Override

    @GetMapping("/{id}")

    @Operation(summary = "根据id查询服务")

    @Parameters({@Parameter(name = "id", description = "服务项id", required = true)})

    public ServeAggregationResDTO findById(@PathVariable("id") Long id) {

        return serveService.findServeDetailById(id);

    }

}

