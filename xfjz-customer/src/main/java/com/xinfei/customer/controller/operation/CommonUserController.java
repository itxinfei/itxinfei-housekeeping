package com.xinfei.customer.controller.operation;



import com.xinfei.api.customer.dto.request.CommonUserPageQueryReqDTO;

import com.xinfei.api.customer.dto.request.CommonUserUpdateReqDTO;

import com.xinfei.api.customer.dto.response.CommonUserResDTO;

import com.xinfei.common.model.PageResult;

import com.xinfei.customer.service.ICommonUserService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei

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

