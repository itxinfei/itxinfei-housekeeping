package com.itxinfei.housekeeping.api.trade;

import com.itxinfei.housekeeping.api.trade.dto.request.JsapiPayReqDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.JsapiPayResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * JSAPI / 小程序支付内部接口
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-trade-jsapi", value = "itxinfei-housekeeping-trade", path = "/trade/inner/jsapi")
public interface JsapiPayApi {

    /**
     * 统一 JSAPI 交易预创建，返回小程序端调起支付参数
     *
     * @param reqDTO JSAPI 支付请求
     * @return 支付响应（含预支付编号与调起参数）
     */
    @PostMapping
    JsapiPayResDTO createJsapiTrading(@RequestBody JsapiPayReqDTO reqDTO);
}
