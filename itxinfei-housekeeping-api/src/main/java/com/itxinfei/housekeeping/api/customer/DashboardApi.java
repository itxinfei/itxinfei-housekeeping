package com.itxinfei.housekeeping.api.customer;

import com.itxinfei.housekeeping.api.customer.dto.response.DashboardPendingCountResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 内部接口 - 运营看板 customer 域待办计数。
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-customer-dashboard", value = "itxinfei-housekeeping-customer", path = "/customer/inner/dashboard")
public interface DashboardApi {

    /**
     * 看板待办计数：待审核认证 + 差评待处理。
     *
     * @return 待办计数
     */
    @GetMapping("/pending-counts")
    DashboardPendingCountResDTO pendingCounts();
}
