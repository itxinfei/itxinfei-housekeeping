package com.itxinfei.housekeeping.trade.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.trade.model.domain.PayNotifyTask;
import com.itxinfei.housekeeping.trade.model.domain.Trading;

/**
 * 业务回调重试服务。
 * <p>
 * 渠道回调把交易单推到已付款后，除了发 MQ（itxinfei-housekeeping 内部消费），
 * 还要给「不在 MQ 体系内」的外部项目（itxinfei-eldercare / itxinfei-social 等）投 HTTP 回调，
 * 失败按指数退避重试。
 *
 * @author itxinfei（心飞为你飞）
 */
public interface PayNotifyTaskService extends IService<PayNotifyTask> {

    /**
     * 支付成功时创建业务回调任务；应用未注册、未配置 notify_url 或任务已存在时静默跳过。
     *
     * @param trading 已付款的交易单
     */
    void createPaySuccessTask(Trading trading);

    /**
     * 扫描并投递到期任务，返回本轮成功条数
     *
     * @return 成功条数
     */
    int dispatchPending();
}
