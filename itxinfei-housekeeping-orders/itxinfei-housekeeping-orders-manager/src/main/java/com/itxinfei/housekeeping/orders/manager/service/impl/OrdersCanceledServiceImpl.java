package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersCanceledMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersCanceled;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCanceledService;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  订单取消服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-19
 */
@Service
public class OrdersCanceledServiceImpl extends ServiceImpl<OrdersCanceledMapper, OrdersCanceled> implements IOrdersCanceledService {

}
