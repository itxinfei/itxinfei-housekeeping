package com.itxinfei.housekeeping.customer.controller.operation;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.customer.model.dto.response.BankAccountResDTO;

import com.itxinfei.housekeeping.customer.service.IBankAccountService;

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

@RestController("operationBankAccountController")

@RequestMapping("/operation/bank-account")

@Tag(name = "运营端 - 银行账户信息相关接口")

public class BankAccountController {



    @Resource

    private IBankAccountService bankAccountService;



    @GetMapping("/{id}")

    @Operation(summary = "根据服务人员/机构id查询银行账户信息")

    public BankAccountResDTO queryByServeProviderId(@PathVariable("id") Long id) {

        return BeanUtil.toBean(bankAccountService.getById(id), BankAccountResDTO.class);

    }

}

