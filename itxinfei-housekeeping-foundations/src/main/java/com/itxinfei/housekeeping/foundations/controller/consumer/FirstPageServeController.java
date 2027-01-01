package com.itxinfei.housekeeping.foundations.controller.consumer;





import com.itxinfei.housekeeping.foundations.model.dto.response.ServeAggregationSimpleResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeAggregationTypeSimpleResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeCategoryResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeSimpleResDTO;

import com.itxinfei.housekeeping.foundations.service.HomeService;

import com.itxinfei.housekeeping.foundations.service.IServeService;

import com.itxinfei.housekeeping.foundations.service.ServeAggregationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;

import java.util.List;



/**

 * <p>

 * 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("consumerServeController")

@RequestMapping("/customer/serve")

@Tag(name = "用户端 - 首页服务查询接口")

public class FirstPageServeController {

    @Resource

    private IServeService serveService;

    @Resource

    private ServeAggregationService serveAggregationService;

    @Resource

    private HomeService homeService;



    @GetMapping("/firstPageServeList")

    @Operation(summary = "首页服务列表")

    @Parameters({@Parameter(name = "regionId", description = "区域id", required = true)})

    public List<ServeCategoryResDTO> serveCategory(@RequestParam("regionId") Long regionId) {

        return homeService.queryServeIconCategoryByRegionIdCache(regionId);

    }



    @GetMapping("/hotServeList")

    @Operation(summary = "首页热门服务列表")

    @Parameters({@Parameter(name = "regionId", description = "区域id", required = true)})

    public List<ServeAggregationSimpleResDTO> listHotServe(@NotNull(message = "regionId不能为空") @RequestParam("regionId") Long regionId) {

        return homeService.findHotServeListByRegionIdCache(regionId);

    }



    @GetMapping("/serveTypeList")

    @Operation(summary = "服务分类列表")

    @Parameters({@Parameter(name = "regionId", description = "区域id", required = true)})

    public List<ServeAggregationTypeSimpleResDTO> serveTypeList(@RequestParam("regionId") Long regionId) {

        return homeService.queryServeTypeListByRegionIdCache(regionId);

    }



    @GetMapping("/search")

    @Operation(summary = "首页服务搜索")

    @Parameters({@Parameter(name = "cityCode", description = "城市编码", required = true), @Parameter(name = "serveTypeId", description = "服务类型id"), @Parameter(name = "keyword", description = "关键词")})

    public List<ServeSimpleResDTO> findServeList(@RequestParam("cityCode") String cityCode,

                                                 @RequestParam(value = "serveTypeId", required = false) Long serveTypeId,

                                                 @RequestParam(value = "keyword", required = false) String keyword) {

        return serveAggregationService.findServeList(cityCode, serveTypeId, keyword);

    }



    @GetMapping("/{id}")

    @Operation(summary = "根据id查询服务")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public ServeAggregationSimpleResDTO findById(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        return serveService.findDetailById(id);

    }

}

