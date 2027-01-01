package com.itxinfei.housekeeping.foundations.controller.operation;



import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeSimpleResDTO;

import com.itxinfei.housekeeping.common.enums.EnableStatusEnum;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeTypePageQueryReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeTypeUpsertReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeTypeResDTO;

import com.itxinfei.housekeeping.foundations.service.IServeTypeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;

import java.util.List;



/**

 * 服务类型相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/26 14:16

 **/

@RestController("operationServeTypeController")

@RequestMapping("/operation/serve-type")

@Tag(name = "运营端 - 服务类型相关接口")

public class ServeTypeController {

    @Resource

    private IServeTypeService serveTypeService;



    @GetMapping("/queryServeTypeListByActiveStatus")

    @Operation(summary = "根据活动状态查询服务类型")

    @Parameters({@Parameter(name = "activeStatus", description = "活动状态，0：草稿，1：禁用，:2：启用")})

    public List<ServeTypeSimpleResDTO> queryServeTypeListByActiveStatus(@RequestParam(value = "activeStatus", required = false) Integer activeStatus) {

        return serveTypeService.queryServeTypeListByActiveStatus(activeStatus);

    }



    @PostMapping

    @Operation(summary = "服务类型新增")

    public void add(@RequestBody ServeTypeUpsertReqDTO serveTypeUpsertReqDTO) {

        serveTypeService.add(serveTypeUpsertReqDTO);

    }



    @PutMapping("/{id}")

    @Operation(summary = "服务类型修改")

    @Parameters({@Parameter(name = "id", description = "服务类型id", required = true)})

    public void update(@NotNull(message = "id不能为空") @PathVariable("id") Long id,

                       @RequestBody ServeTypeUpsertReqDTO serveTypeUpsertReqDTO) {

        serveTypeService.update(id, serveTypeUpsertReqDTO);

    }



    @PutMapping("/activate/{id}")

    @Operation(summary = "服务类型启用")

    @Parameters({@Parameter(name = "id", description = "服务类型id", required = true)})

    public void activate(@PathVariable("id") Long id) {

        serveTypeService.activate(id);

    }



    @PutMapping("/deactivate/{id}")

    @Operation(summary = "服务类型禁用")

    @Parameters({@Parameter(name = "id", description = "服务类型id", required = true)})

    public void deactivate(@PathVariable("id") Long id) {

        serveTypeService.deactivate(id);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "服务类型删除")

    @Parameters({@Parameter(name = "id", description = "服务类型id", required = true)})

    public void delete(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        serveTypeService.deleteById(id);

    }



    @GetMapping("/page")

    @Operation(summary = "服务类型分页查询")

    public PageResult<ServeTypeResDTO> page(ServeTypePageQueryReqDTO serveTypePageQueryReqDTO) {

        return serveTypeService.page(serveTypePageQueryReqDTO);

    }

}

