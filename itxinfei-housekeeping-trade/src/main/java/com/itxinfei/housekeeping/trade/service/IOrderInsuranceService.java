package com.itxinfei.housekeeping.trade.service;

import com.itxinfei.housekeeping.api.trade.dto.response.InsuranceResDTO;
import com.itxinfei.housekeeping.trade.model.domain.OrderInsurance;

/**
 * 订单保障（保险随单，需求文档 26 §3）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface IOrderInsuranceService {

    /**
     * 支付成功后登记保障（幂等）；关闭开关时不产生记录
     *
     * @param ordersId       订单id
     * @param tradingOrderNo 交易单号
     */
    void registerOnPaid(Long ordersId, Long tradingOrderNo);

    /**
     * 出单，幂等
     */
    OrderInsurance issue(Long ordersId);

    /**
     * 退保：仅已生效 → 已退保
     */
    OrderInsurance cancel(Long ordersId);

    /**
     * 理赔：仅已生效可理赔，置为已理赔
     */
    OrderInsurance claim(Long ordersId);

    /**
     * 查询，无记录返回 null
     */
    OrderInsurance get(Long ordersId);

    /**
     * 批量重试待出单/失败记录，返回本轮处理条数
     */
    int retryPending(int limit);

    /**
     * 转对外 DTO
     */
    InsuranceResDTO toResDTO(OrderInsurance insurance);
}
