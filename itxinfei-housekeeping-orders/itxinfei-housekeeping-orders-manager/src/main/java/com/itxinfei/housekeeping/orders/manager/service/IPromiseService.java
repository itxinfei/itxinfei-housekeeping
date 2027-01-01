package com.itxinfei.housekeeping.orders.manager.service;

import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.ServeStartReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;

import java.time.LocalDateTime;

/**
 * 服务承诺（需求文档 26 §4）：超时必赔、不满意重做
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface IPromiseService {

    /**
     * 打卡后判定超时必赔，命中则写记录并按开关自动建工单
     *
     * @param orders      订单（含预约开始时间）
     * @param ordersServe 服务单
     * @param reqDTO      打卡请求（含迟到原因与举证图）
     * @param actualTime  实际打卡时间
     */
    void judgeLate(Orders orders, OrdersServe ordersServe, ServeStartReqDTO reqDTO, LocalDateTime actualTime);

    /**
     * 客户申请不满意重做，返回生成的工单
     */
    AfterSaleTicketSimpleResDTO applyRedo(Long ordersId, Long userId);
}
