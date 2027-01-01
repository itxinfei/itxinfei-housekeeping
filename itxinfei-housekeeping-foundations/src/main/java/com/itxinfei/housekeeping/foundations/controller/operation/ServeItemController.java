package com.itxinfei.housekeeping.foundations.controller.operation;





import com.itxinfei.housekeeping.api.foundations.dto.response.ServeItemResDTO;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeItemPageQueryReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeItemUpsertReqDTO;

import com.itxinfei.housekeeping.foundations.service.IServeItemService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;



/**

 * <p>

 * 服务表 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationServeItemController")

@RequestMapping("/operation/serve-item")

@Tag(name = "运营端 - 服务项相关接口")

public class ServeItemController {

    @Resource

    private IServeItemService serveItemService;



    @PostMapping

    @Operation(summary = "服务项新增")

    public void add(@RequestBody ServeItemUpsertReqDTO serveItemUpsertReqDTO) {

        serveItemService.add(serveItemUpsertReqDTO);

    }



    @PutMapping("/{id}")

    @Operation(summary = "服务项修改")

    @Parameters({@Parameter(name = "id", description = "服务项id", required = true)})

    public void update(@NotNull(message = "id不能为空") @PathVariable("id") Long id, @RequestBody ServeItemUpsertReqDTO serveItemUpsertReqDTO) {

        serveItemService.update(id, serveItemUpsertReqDTO);

    }





    @PutMapping("/activate/{id}")    //启用状态，1：禁用，:2：启用

    @Operation(summary = "服务项启用")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void activate(@PathVariable("id") Long id) {

        serveItemService.activate(id);

    }



    @PutMapping("/deactivate/{id}")

    @Operation(summary = "服务项禁用")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void deactivate(@PathVariable("id") Long id) {

        serveItemService.deactivate(id);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "服务项删除")

    @Parameters({@Parameter(name = "id", description = "服务项id", required = true)})

    public void delete(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        serveItemService.deleteById(id);

    }



    @GetMapping("/page")

    @Operation(summary = "服务项分页查询")

    public PageResult<ServeItemResDTO> page(ServeItemPageQueryReqDTO serveItemPageQueryReqDTO) {

        return serveItemService.page(serveItemPageQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "根据id查询服务项")

    @Parameters({@Parameter(name = "id", description = "服务项id", required = true)})

    public ServeItemResDTO findById(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        return serveItemService.queryServeItemAndTypeById(id);

    }

}

