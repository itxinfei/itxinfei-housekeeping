package com.itxinfei.housekeeping.customer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.customer.model.domain.BankAccount;
import com.itxinfei.housekeeping.customer.model.dto.request.BankAccountUpsertReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.BankAccountResDTO;

/**
 * <p>
 * 银行账户 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-06
 */
public interface IBankAccountService extends IService<BankAccount> {

    /**
     * 新增或更新
     *
     * @param bankAccountUpsertReqDTO 银行账号新增或更新模型
     */
    void upsert(BankAccountUpsertReqDTO bankAccountUpsertReqDTO);
}
