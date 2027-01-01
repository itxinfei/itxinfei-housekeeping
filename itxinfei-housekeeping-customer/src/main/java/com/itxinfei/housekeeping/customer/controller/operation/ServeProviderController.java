package com.itxinfei.housekeeping.customer.controller.operation;





import com.itxinfei.housekeeping.api.customer.dto.request.ServerProviderUpdateStatusReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderResDTO;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.ServeProviderPageQueryReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderBasicInformationResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderListResDTO;

import com.itxinfei.housekeeping.customer.service.IServeProviderService;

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

 * 服务人员/机构相关接口

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationServeProviderController")

@RequestMapping("/operation/serve-provider")

@Tag(name = "运营端 - 服务人员或机构相关接口")

public class ServeProviderController {

    @Resource

    private IServeProviderService serveProviderService;



    @GetMapping("/pageQueryAgency")

    @Operation(summary = "机构分页查询")

    public PageResult<ServeProviderListResDTO> pageQueryAgency(ServeProviderPageQueryReqDTO serveProviderPageQueryReqDTO) {

        return serveProviderService.pageQueryAgency(serveProviderPageQueryReqDTO);

    }



    @GetMapping("/pageQueryWorker")

    @Operation(summary = "服务人员分页查询")

    public PageResult<ServeProviderListResDTO> pageQueryWorker(ServeProviderPageQueryReqDTO serveProviderPageQueryReqDTO) {

        return serveProviderService.pageQueryWorker(serveProviderPageQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "服务人员/机构详情")

    @Parameters({@Parameter(name = "id", description = "服务人员/机构id", required = true)})

    public ServeProviderResDTO detail(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        return serveProviderService.findServeProviderInfo(id);

    }



    @PutMapping("/updateStatus")

    @Operation(summary = "账号冻结/解冻")

    public void updateStatus(@RequestBody ServerProviderUpdateStatusReqDTO serverProviderUpdateStatusReqDTO) {

        serveProviderService.updateStatus(serverProviderUpdateStatusReqDTO);

    }



    @GetMapping("/basicInformation/{id}")

    @Operation(summary = "服务人员/机构基本信息")

    @Parameters({@Parameter(name = "id", description = "服务人员/机构id", required = true)})

    public ServeProviderBasicInformationResDTO findBasicInformationById(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        return serveProviderService.findBasicInformationById(id);

    }

}

