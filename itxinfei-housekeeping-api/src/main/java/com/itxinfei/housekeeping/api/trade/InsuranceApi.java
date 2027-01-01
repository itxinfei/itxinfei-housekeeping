package com.itxinfei.housekeeping.api.trade;

import com.itxinfei.housekeeping.api.trade.dto.response.InsuranceResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 订单保障（保险）内部接口（需求文档 26 §3.4）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@FeignClient(contextId = "itxinfei-housekeeping-trade", value = "itxinfei-housekeeping-trade", path = "/trade/inner/insurance")
public interface InsuranceApi {

    /**
     * 查订单保障，无记录返回 null
     */
    @GetMapping("/{ordersId}")
    InsuranceResDTO get(@PathVariable("ordersId") Long ordersId);

    /**
     * 手动/补偿出单，幂等
     */
    @PostMapping("/issue")
    InsuranceResDTO issue(@RequestParam("ordersId") Long ordersId);

    /**
     * 退保
     */
    @PostMapping("/cancel")
    InsuranceResDTO cancel(@RequestParam("ordersId") Long ordersId);

    /**
     * 理赔：工单结案"走保险"时调用，置为已理赔
     */
    @PostMapping("/claim")
    InsuranceResDTO claim(@RequestParam("ordersId") Long ordersId);
}
