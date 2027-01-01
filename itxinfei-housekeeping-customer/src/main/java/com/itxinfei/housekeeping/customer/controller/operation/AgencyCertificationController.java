package com.itxinfei.housekeeping.customer.controller.operation;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.customer.model.dto.response.AgencyCertificationResDTO;

import com.itxinfei.housekeeping.customer.service.IAgencyCertificationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("operationAgencyCertificationController")

@RequestMapping("/operation/agency-certification")

@Tag(name = "运营端 - 机构认证信息相关接口")

public class AgencyCertificationController {



    @Resource

    private IAgencyCertificationService agencyCertificationService;



    @GetMapping("/{id}")

    @Operation(summary = "根据机构id查询认证信息")

    public AgencyCertificationResDTO queryById(@PathVariable("id") Long id) {

        return BeanUtil.toBean(agencyCertificationService.getById(id), AgencyCertificationResDTO.class);

    }

}

