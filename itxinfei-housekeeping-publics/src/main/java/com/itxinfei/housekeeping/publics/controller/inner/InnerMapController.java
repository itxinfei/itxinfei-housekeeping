package com.itxinfei.housekeeping.publics.controller.inner;



import com.itxinfei.housekeeping.api.publics.MapApi;

import com.itxinfei.housekeeping.api.publics.dto.response.LocationResDTO;

import com.itxinfei.housekeeping.thirdparty.core.map.MapService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 内部接口 - 地址相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/10 09:57

 **/

@RestController

@RequestMapping("/inner/map")

@Tag(name = "内部接口 - 地图服务相关接口")

public class InnerMapController implements MapApi {

    @Resource

    private MapService mapService;



    @Override

    @GetMapping("/getLocationByAddress")

    @Operation(summary = "根据地址查询经纬度")

    @Parameters({@Parameter(name = "address", description = "地址", required = true)})

    public LocationResDTO getLocationByAddress(@RequestParam("address") String address) {

        String location = mapService.getLocationByAddress(address);

        return new LocationResDTO(location);

    }

}

