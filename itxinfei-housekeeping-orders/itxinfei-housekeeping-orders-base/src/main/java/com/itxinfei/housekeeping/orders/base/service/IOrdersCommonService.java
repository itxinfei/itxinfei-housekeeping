package com.itxinfei.housekeeping.orders.base.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderUpdateStatusDTO;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
public interface IOrdersCommonService extends IService<Orders> {

    Integer updateStatus(OrderUpdateStatusDTO orderUpdateStatusReqDTO);
}
