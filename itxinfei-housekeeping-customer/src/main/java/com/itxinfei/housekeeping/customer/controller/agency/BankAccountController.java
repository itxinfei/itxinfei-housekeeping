package com.itxinfei.housekeeping.customer.controller.agency;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.common.model.CurrentUserInfo;

import com.itxinfei.housekeeping.customer.model.domain.BankAccount;

import com.itxinfei.housekeeping.customer.model.dto.request.BankAccountUpsertReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.BankAccountResDTO;

import com.itxinfei.housekeeping.customer.service.IBankAccountService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("agencyBankAccountController")

@RequestMapping("/agency/bank-account")

@Tag(name = "机构端 - 银行账户信息相关接口")

public class BankAccountController {



    @Resource

    private IBankAccountService bankAccountService;



    @PostMapping

    @Operation(summary = "新增或更新银行账号信息")

    public void queryByServeProviderId(@RequestBody BankAccountUpsertReqDTO bankAccountUpsertReqDTO) {

        CurrentUserInfo currentUserInfo = UserContext.currentUser();

        bankAccountUpsertReqDTO.setId(currentUserInfo.getId());

        bankAccountUpsertReqDTO.setType(currentUserInfo.getUserType());

        bankAccountService.upsert(bankAccountUpsertReqDTO);

    }



    @GetMapping("/currentUserBankAccount")

    @Operation(summary = "获取当前用户银行账号")

    public BankAccountResDTO queryCurrentUserBankAccount() {

        BankAccount bankAccount = bankAccountService.getById(UserContext.currentUserId());

        return BeanUtil.toBean(bankAccount, BankAccountResDTO.class);

    }

}

