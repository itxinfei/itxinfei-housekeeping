package com.itxinfei.housekeeping.customer.controller.inner;





import com.itxinfei.housekeeping.api.customer.ServeProviderApi;

import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderResDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderSimpleResDTO;

import com.itxinfei.housekeeping.customer.service.IServeProviderService;

import com.itxinfei.housekeeping.customer.service.IServeProviderSettingsService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;

import java.util.Map;



/**

 * <p>

 * 服务人员/机构表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-17

 */

@RestController

@RequestMapping("/inner/serve-provider")

@Tag(name = "内部接口 - 服务人员、机构相关接口")

public class InnerServeProviderController implements ServeProviderApi {

    @Resource

    private IServeProviderService serveProviderService;



    @Resource

    private IServeProviderSettingsService serveProviderSettingsService;





    @Override

    @GetMapping("/{id}")

    @Operation(summary = "服务人员/机构详情")

    @Parameters({@Parameter(name = "id", description = "服务人员/机构id", required = true)})

    public ServeProviderResDTO getDetail(@PathVariable("id") Long id) {

        return serveProviderService.findServeProviderInfo(id);

    }



    @Override

    @GetMapping("/batchCityCode")

    @Operation(summary = "批量获取服务人员或机构所在城市编码")

    public Map<Long, String> batchCityCode(@RequestParam(value = "ids") List<Long> ids) {

        return serveProviderSettingsService.findManyCityCodeOfServeProvider(ids);

    }



    @Override

    public Map<Long, Integer> batchGetProviderType(List<Long> ids) {

        return null;

    }



    @Override

    public List<ServeProviderSimpleResDTO> batchGet(List<Long> ids) {

        return serveProviderService.batchGet(ids);

    }

}

