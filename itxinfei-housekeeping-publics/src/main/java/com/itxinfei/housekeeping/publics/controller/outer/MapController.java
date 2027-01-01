package com.itxinfei.housekeeping.publics.controller.outer;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.publics.model.dto.response.MapLocationResDTO;

import com.itxinfei.housekeeping.thirdparty.core.map.MapService;

import com.itxinfei.housekeeping.thirdparty.dto.MapLocationDTO;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;



/**

 * 用户端 - 地址相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/10 09:57

 **/

@RestController

@RequestMapping("/map")

@Tag(name = "地图服务相关接口")

public class MapController {

    @Resource

    private MapService mapService;



    @GetMapping("/regeo")

    @Operation(summary = "根据经纬度查询地址信息")

    @Parameters({@Parameter(name = "location", description = "经纬度", required = true)})

    public MapLocationResDTO getCityCodeByLocation(@NotNull(message = "坐标不能为空") @RequestParam("location") String location) {

        MapLocationDTO mapLocationDTO = mapService.getCityCodeByLocation(location);

        return BeanUtil.toBean(mapLocationDTO, MapLocationResDTO.class);

    }

}

