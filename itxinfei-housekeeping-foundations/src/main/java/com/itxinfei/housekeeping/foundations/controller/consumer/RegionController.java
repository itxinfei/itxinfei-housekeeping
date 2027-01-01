package com.itxinfei.housekeeping.foundations.controller.consumer;





import com.itxinfei.housekeeping.api.foundations.dto.response.RegionSimpleResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.RegionDisplayResDTO;

import com.itxinfei.housekeeping.foundations.service.HomeService;

import com.itxinfei.housekeeping.foundations.service.IRegionService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * <p>

 * 区域表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@RestController("consumerRegionController")

@RequestMapping("/consumer/region")

@Tag(name = "用户端 - 区域相关接口")

public class RegionController {

    @Resource

    private HomeService homeService;

    @Resource

    private IRegionService regionService;



    @GetMapping("/activeRegionList")

    @Operation(summary = "已开通服务区域列表")

    public List<RegionSimpleResDTO> activeRegionList() {

        return homeService.queryActiveRegionListCache();

    }



}

