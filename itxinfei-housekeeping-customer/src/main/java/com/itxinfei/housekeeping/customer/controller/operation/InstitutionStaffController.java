package com.itxinfei.housekeeping.customer.controller.operation;





import com.itxinfei.housekeeping.api.customer.dto.request.InstitutionStaffPageQueryReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.InstitutionStaffResDTO;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.service.IInstitutionStaffService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * <p>

 * 运营端 - 机构下属服务人员相关接口

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationInstitutionStaffController")

@RequestMapping("/operation/institution-staff")

@Tag(name = "运营端 - 机构下属服务人员相关接口")

public class InstitutionStaffController {

    @Resource

    private IInstitutionStaffService institutionStaffService;



    @GetMapping("/page")

    @Operation(summary = "分页查询")

    public PageResult<InstitutionStaffResDTO> page(InstitutionStaffPageQueryReqDTO institutionStaffPageQueryReqDTO) {

        return institutionStaffService.pageQuery(institutionStaffPageQueryReqDTO);

    }

}

