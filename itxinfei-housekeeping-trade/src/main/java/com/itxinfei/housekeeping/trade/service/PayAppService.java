package com.itxinfei.housekeeping.trade.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.trade.model.domain.PayApp;

/**
 * 支付应用服务
 *
 * @author itxinfei（心飞为你飞）
 */
public interface PayAppService extends IService<PayApp> {

    /**
     * 按应用标识查询（不过滤启用状态）
     *
     * @param appKey 应用标识，如 itxinfei-eldercare.app
     * @return 应用，不存在返回 null
     */
    PayApp findByAppKey(String appKey);

    /**
     * 按应用标识查询并校验可用；不存在或已停用时抛出业务异常，异常信息会透出到 INNER_ERROR
     *
     * @param appKey 应用标识
     * @return 启用的应用
     */
    PayApp requireEnabled(String appKey);
}
