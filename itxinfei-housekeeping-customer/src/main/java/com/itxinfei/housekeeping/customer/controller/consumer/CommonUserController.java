package com.itxinfei.housekeeping.customer.controller.consumer;



import cn.dev33.satoken.stp.StpUtil;

import com.itxinfei.housekeeping.common.annotation.Idempotent;

import com.itxinfei.housekeeping.customer.service.ICommonUserService;

import com.itxinfei.housekeeping.customer.service.ICommonUserCancelApplyService;

import com.itxinfei.housekeeping.customer.model.dto.response.CommonUserCancelStatusResDTO;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * 普通用户相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/7 19:34

 **/

@RestController("consumerCommonUserController")

@RequestMapping("/consumer/common-user")

@Tag(name = "用户端 - 普通用户相关接口")

public class CommonUserController {

    @Resource

    private ICommonUserService commonUserService;

    @Resource

    private ICommonUserCancelApplyService commonUserCancelApplyService;



    @PutMapping

    @Operation(summary = "更新用户手机号")

    @Parameters({@Parameter(name = "phoneCode", description = "微信手机号授权码", required = true)})

    @Idempotent(keySpel = "#{phoneCode}", expireSeconds = 60, message = "手机号更新处理中，请勿重复提交")

    public void update(@RequestParam("phoneCode") String phoneCode) {

        commonUserService.updatePhone(phoneCode);

    }

    /**
     * 退出登录：服务端同步失效当前 token（CU-AUTH-002）
     */
    @PostMapping("/logout")

    @Operation(summary = "退出登录")

    public void logout() {
        StpUtil.logout();
    }

    /**
     * 申请注销账号：前置校验通过后进入 30 天冷静期，并立即登出
     */
    @PostMapping("/cancel")

    @Operation(summary = "申请注销账号")

    public void cancel() {
        commonUserCancelApplyService.apply(UserContext.currentUserId());
    }

    /**
     * 撤销注销：冷静期内可撤销，恢复账号正常使用
     */
    @PostMapping("/cancel/revoke")

    @Operation(summary = "撤销注销申请")

    public void revokeCancel() {
        commonUserCancelApplyService.revoke(UserContext.currentUserId());
    }

    /**
     * 查询注销申请状态（冷静期展示与撤销入口）
     */
    @GetMapping("/cancel/status")

    @Operation(summary = "查询注销申请状态")

    public CommonUserCancelStatusResDTO cancelStatus() {
        return commonUserCancelApplyService.getStatus(UserContext.currentUserId());
    }



}

