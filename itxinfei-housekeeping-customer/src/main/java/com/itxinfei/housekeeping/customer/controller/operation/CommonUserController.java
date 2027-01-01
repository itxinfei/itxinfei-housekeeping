package com.itxinfei.housekeeping.customer.controller.operation;



import com.itxinfei.housekeeping.api.customer.dto.request.CommonUserPageQueryReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.request.CommonUserUpdateReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.CommonUserResDTO;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.service.ICommonUserService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("operationCommonUserController")

@RequestMapping("/operation/common-user")

@Tag(name = "运营端 - 普通用户相关接口")

public class CommonUserController {



    @Resource

    private ICommonUserService commonUserService;



    @GetMapping("/page")

    @Operation(summary = "普通用户分页查询")

    public PageResult<CommonUserResDTO> page(CommonUserPageQueryReqDTO commonUserPageQueryReqDTO) {

        return commonUserService.page(commonUserPageQueryReqDTO);

    }



    @PutMapping("/updateStatus")

    @Operation(summary = "账号冻结/解冻")

    public void updateStatus(@RequestBody CommonUserUpdateReqDTO commonUserUpdateReqDTO) {

        commonUserService.updateStatus(commonUserUpdateReqDTO);

    }

}

