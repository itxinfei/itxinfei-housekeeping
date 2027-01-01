package com.itxinfei.housekeeping.customer.service;

import com.itxinfei.housekeeping.customer.model.dto.response.CommonUserCancelStatusResDTO;

/**
 * 账号注销申请服务（CU-AUTH-002）
 *
 * <p>流程：前置校验（无进行中订单、无未使用券）→ 进入冷静期（可撤销）→ 到期由定时任务执行注销。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface ICommonUserCancelApplyService {

    /**
     * 账号注销状态枚举值
     */
    int STATUS_GRACE = 0;
    int STATUS_CANCELED = 1;
    int STATUS_REVOKED = 2;

    /**
     * 申请注销：校验通过后进入冷静期，并立即登出当前 token
     *
     * @param userId 用户id
     */
    void apply(Long userId);

    /**
     * 撤销注销：冷静期内可撤销，恢复账号正常使用
     *
     * @param userId 用户id
     */
    void revoke(Long userId);

    /**
     * 查询注销申请状态
     *
     * @param userId 用户id
     * @return 申请状态（含状态与预计执行时间），无记录时 status 为 null
     */
    CommonUserCancelStatusResDTO getStatus(Long userId);

    /**
     * 执行到期注销（定时任务调用）：账号逻辑删除 + 个人信息脱敏
     */
    void executeCanceled();
}
