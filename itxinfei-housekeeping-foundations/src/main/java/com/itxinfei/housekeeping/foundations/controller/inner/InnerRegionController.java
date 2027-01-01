package com.itxinfei.housekeeping.foundations.controller.inner;





import com.itxinfei.housekeeping.api.foundations.RegionApi;

import com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO;

import com.itxinfei.housekeeping.api.foundations.dto.response.RegionServeInfoResDTO;
import com.itxinfei.housekeeping.api.foundations.dto.response.RegionSimpleResDTO;

import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;

import com.itxinfei.housekeeping.foundations.model.dto.response.ConfigRegionResDTO;

import com.itxinfei.housekeeping.foundations.service.IConfigRegionService;

import com.itxinfei.housekeeping.foundations.service.IRegionService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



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

@RestController

@RequestMapping("/inner/region")

@Tag(name = "内部接口 - 区域相关接口")

public class InnerRegionController implements RegionApi {

    @Resource
    private IConfigRegionService configRegionService;

    @Resource
    private IRegionService regionService;



    @Override

    @GetMapping("/findAllConfigRegion")

    @Operation(summary = "查询所有区域配置")

    public List<ConfigRegionInnerResDTO> findAll() {

        return configRegionService.queryAll();

    }



    @Override

    @GetMapping("/findConfigRegionById/{id}")

    @Operation(summary = "根据区域id查询区域配置")

    @Parameter(name = "id", description = "区域id", required = true)

    public ConfigRegionInnerResDTO findConfigRegionById(@PathVariable("id") Long id) {

        ConfigRegionResDTO configRegionResDTO = configRegionService.queryById(id);

        return BeanUtils.toBean(configRegionResDTO, ConfigRegionInnerResDTO.class);

    }



    @Override

    @GetMapping("/findConfigRegionByCityCode")

    @Operation(summary = "根据城市编码获取区域配置信息")

    @Parameter(name = "cityCode", description = "城市编码", required = true)

    public ConfigRegionInnerResDTO findConfigRegionByCityCode(@RequestParam("cityCode") String cityCode) {

        return configRegionService.queryByCityCode(cityCode);

    }

    @Override
    @GetMapping("/activeCityCodes")
    @Operation(summary = "已开通服务城市编码列表")
    public List<String> activeCityCodes() {
        return regionService.queryActiveRegionList().stream()
                .map(RegionSimpleResDTO::getCityCode)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
    }

}

