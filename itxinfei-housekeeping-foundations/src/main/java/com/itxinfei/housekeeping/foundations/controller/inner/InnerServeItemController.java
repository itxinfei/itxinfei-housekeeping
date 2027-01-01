package com.itxinfei.housekeeping.foundations.controller.inner;





import com.itxinfei.housekeeping.api.foundations.ServeItemApi;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeItemResDTO;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeItemSimpleResDTO;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeCategoryResDTO;

import com.itxinfei.housekeeping.foundations.service.IServeItemService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * <p>

 * 内部接口 - 服务项相关接口

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@RestController

@RequestMapping("/inner/serve-item")

@Tag(name = "内部接口 - 服务项相关接口")

public class InnerServeItemController implements ServeItemApi {

    @Resource

    private IServeItemService serveItemService;



    @Override

    @GetMapping("/{id}")

    @Operation(summary = "根据id查询服务项")

    @Parameters({@Parameter(name = "id", description = "服务项id", required = true)})

    public ServeItemResDTO findById(@PathVariable("id") Long id) {

        return serveItemService.queryServeItemAndTypeById(id);

    }



    @Override

    @GetMapping("/listByIds")

    @Operation(summary = "根据id列表查询服务项")

    public List<ServeItemSimpleResDTO> listByIds(@RequestParam("ids") List<Long> ids) {

        return serveItemService.queryServeItemListByIds(ids);

    }



    @Override

    @GetMapping("/queryActiveServeItemCategory")

    @Operation(summary = "查询启用状态的服务项目录")

    public List<ServeTypeCategoryResDTO> queryActiveServeItemCategory() {

        return serveItemService.queryActiveServeItemCategory();

    }

}

