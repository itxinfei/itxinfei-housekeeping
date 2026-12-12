package com.itxinfei.housekeeping.api.orders;

import com.itxinfei.housekeeping.api.orders.dto.request.OrderSeizeReqDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(contextId = "itxinfei-housekeeping-orders-seize", value = "itxinfei-housekeeping-orders-seize", path = "/orders-seize/inner/seize")
public interface OrdersSeizeApi {

    /**
     * 机器抢单
     *
     * @param orderSeizeReqDTO
     */
    @PostMapping("")
    void machineSeize(@RequestBody OrderSeizeReqDTO orderSeizeReqDTO);

    /**
     * 运营人工指派服务者/机构（复用抢单核心校验与扣库存链路，来源标记为人工指派）
     *
     * @param orderSeizeReqDTO 抢单模型：seizeId=订单id，serveProviderId/serveProviderType 为被指派人
     */
    @PostMapping("/manual-assign")
    void manualAssign(@RequestBody OrderSeizeReqDTO orderSeizeReqDTO);

}
