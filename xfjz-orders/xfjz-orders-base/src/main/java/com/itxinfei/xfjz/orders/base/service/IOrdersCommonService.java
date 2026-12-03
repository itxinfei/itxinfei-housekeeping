package com.itxinfei.xfjz.orders.base.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.xfjz.orders.base.model.domain.Orders;
import com.itxinfei.xfjz.orders.base.model.dto.OrderUpdateStatusDTO;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author itxinfei
 * @since 2023-08-02
 */
public interface IOrdersCommonService extends IService<Orders> {

    Integer updateStatus(OrderUpdateStatusDTO orderUpdateStatusReqDTO);
}
