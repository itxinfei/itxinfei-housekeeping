package com.itxinfei.housekeeping.trade.handler;

import com.itxinfei.housekeeping.trade.model.domain.Trading;

/**
 * jsapi下单处理
 *
 * @author itxinfei（心飞为你飞）
 */
public interface JsapiPayHandler {

    /**
     * 创建交易
     *
     * @param tradingEntity 交易单
     */
    void createJsapiTrading(Trading tradingEntity);
}
