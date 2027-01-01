package com.itxinfei.housekeeping.api.trade;

import com.itxinfei.housekeeping.api.trade.dto.response.TradingResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-trade", value = "itxinfei-housekeeping-trade", path = "/trade/inner/tradings")
public interface TradingApi {

    /**
     * 根据交易单号查询交易单的交易结果，与findTradByTradingOrderNo不同的是当支付中时会立即调用第三方支付系统查询支付结果
     *
     * @param tradingOrderNo 订单号
     * @return 交易单数据
     */
    @GetMapping("/findTradResultByTradingOrderNo")
    TradingResDTO findTradResultByTradingOrderNo(@RequestParam("tradingOrderNo") Long tradingOrderNo);

    /**
     * 线下收款确认（现金/对公转账）：由运营确认到账后调用，把线下交易单置为已付款并通知订单侧。
     * <p>
     * 仅允许 OFFLINE 渠道；实收金额必须与交易单应收金额一致；重复调用幂等。
     *
     * @param productOrderNo 业务订单号（orders.id）
     * @param actualAmount   实收金额（元，两位小数）
     * @param operator       操作人标识，落库备查
     * @param memo           备注
     * @return 是否成功
     */
    @PostMapping("/confirm-offline")
    Boolean confirmOfflinePay(@RequestParam("productOrderNo") Long productOrderNo,
                              @RequestParam("actualAmount") BigDecimal actualAmount,
                              @RequestParam(value = "operator", required = false) String operator,
                              @RequestParam(value = "memo", required = false) String memo);
}
