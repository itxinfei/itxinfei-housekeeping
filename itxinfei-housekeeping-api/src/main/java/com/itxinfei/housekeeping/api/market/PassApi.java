package com.itxinfei.housekeeping.api.market;

import com.itxinfei.housekeeping.api.market.dto.request.PassApplyReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassApplyResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassUserResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 内部接口 - 次卡/权益包（MK-CARD-001）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@FeignClient(contextId = "itxinfei-housekeeping-market-pass", value = "itxinfei-housekeeping-market", path = "/market/inner/pass")
public interface PassApi {

    /**
     * 查询用户可用次卡（未过期且有剩余次数）
     *
     * @param userId 用户id
     * @return 次卡列表
     */
    @GetMapping("/list-by-user")
    List<PassUserResDTO> listByUser(@RequestParam("userId") Long userId);

    /**
     * 下单核销：扣减一次并返回拆分后的抵扣金额（全局事务内调用，失败回滚）。
     * 07 方案：折扣只作用于服务费原价，上门费不参与折扣、随后整免。
     *
     * @param reqDTO 核销请求
     * @return 核销结果（折扣额 + 免上门费额）
     */
    @PostMapping("/apply")
    PassApplyResDTO apply(@RequestBody PassApplyReqDTO reqDTO);

    /**
     * 按订单回退核销（取消订单时调用）
     *
     * @param ordersId 订单id
     */
    @PostMapping("/back-by-orders")
    void backByOrdersId(@RequestParam("ordersId") Long ordersId);
}
