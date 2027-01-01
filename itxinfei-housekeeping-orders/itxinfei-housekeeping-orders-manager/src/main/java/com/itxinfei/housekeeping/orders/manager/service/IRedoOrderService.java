package com.itxinfei.housekeeping.orders.manager.service;

import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;

/**
 * 不满意重做单（需求文档 26 §4.3 REDO）
 * <p>一张 0 元订单 + 一条直派原服务者的服务单，走正常的打卡/完工/售后期链路。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface IRedoOrderService {

    /**
     * 生成重做单：0 元订单（免支付直接进入待服务）+ 直派原服务者
     *
     * @param origin      原订单（已完成）
     * @param originServe 原服务单（提供原服务者与城市/地址等快照）
     * @param ticketId    关联的重做工单id，仅用于日志排查
     * @return 新生成的 0 元重做订单id
     */
    Long createRedoOrder(Orders origin, OrdersServe originServe, Long ticketId);
}
