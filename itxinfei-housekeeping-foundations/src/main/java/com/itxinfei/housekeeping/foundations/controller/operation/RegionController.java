package com.itxinfei.housekeeping.foundations.controller.operation;





import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.foundations.dto.response.RegionSimpleResDTO;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.foundations.model.domain.Region;

import com.itxinfei.housekeeping.foundations.model.dto.request.RegionPageQueryReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.request.RegionUpsertReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.RegionResDTO;

import com.itxinfei.housekeeping.foundations.service.HomeService;

import com.itxinfei.housekeeping.foundations.service.IRegionService;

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

 * 区域表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationRegionController")

@RequestMapping("/operation/region")

@Tag(name = "运营端 - 区域相关接口")

public class RegionController {

    @Resource

    private IRegionService regionService;

    @Resource

    private HomeService homeService;



    @GetMapping("/activeRegionList")

    @Operation(summary = "已开通服务区域列表")

    public List<RegionSimpleResDTO> activeRegionList() {

        return regionService.queryActiveRegionList();

    }



    @PostMapping

    @Operation(summary = "区域新增")

    public void add(@RequestBody RegionUpsertReqDTO regionUpsertReqDTO) {

        regionService.add(regionUpsertReqDTO);

    }



    @PutMapping("/{id}")

    @Operation(summary = "区域修改")

    @Parameters({@Parameter(name = "id", description = "区域id", required = true), @Parameter(name = "managerName", description = "负责人名称", required = true), @Parameter(name = "managerPhone", description = "负责人电话", required = true)})

    public void update(@NotNull(message = "id不能为空") @PathVariable("id") Long id,

                       @RequestParam("managerName") String managerName,

                       @RequestParam("managerPhone") String managerPhone) {

        regionService.update(id, managerName, managerPhone);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "区域删除")

    @Parameters({@Parameter(name = "id", description = "区域id", required = true)})

    public void delete(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        regionService.deleteById(id);

    }



    @GetMapping("/page")

    @Operation(summary = "区域分页查询")

    public PageResult<RegionResDTO> page(RegionPageQueryReqDTO regionPageQueryReqDTO) {

        return regionService.page(regionPageQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "根据id查询")

    @Parameters({@Parameter(name = "id", description = "区域id", required = true)})

    public RegionResDTO findById(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        Region region = regionService.getById(id);

        return BeanUtil.toBean(region, RegionResDTO.class);

    }



    @PutMapping("/activate/{id}")

    @Operation(summary = "区域启用")

    @Parameters({@Parameter(name = "id", description = "区域id", required = true)})

    public void activate(@PathVariable("id") Long id) {

        regionService.active(id);

    }



    @PutMapping("/deactivate/{id}")

    @Operation(summary = "区域禁用")

    @Parameters({@Parameter(name = "id", description = "区域id", required = true)})

    public void deactivate(@PathVariable("id") Long id) {

        regionService.deactivate(id);

    }



    @PutMapping("/refreshRegionRelateCaches/{id}")

    @Operation(summary = "刷新区域相关缓存")

    public void refreshRegionRelateCaches(@PathVariable("id") Long id) {

        homeService.refreshRegionRelateCaches(id);

    }

}

