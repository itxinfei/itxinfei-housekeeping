package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersRefundMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersRefund;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersRefundService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单退款表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-07
 */
@Service
public class OrdersRefundServiceImpl extends ServiceImpl<OrdersRefundMapper, OrdersRefund> implements IOrdersRefundService {

    /**
     * 查询指定数量的退款订单
     *
     * @param count 数量
     */
    @Override
    public List<OrdersRefund> queryRefundOrderListByCount(Integer count) {
        LambdaQueryWrapper<OrdersRefund> queryWrapper = Wrappers.<OrdersRefund>lambdaQuery()
                .orderByAsc(OrdersRefund::getCreateTime);
        // 不用 last("limit N")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        return baseMapper.selectList(queryWrapper).stream()
                .limit(count == null ? 0 : count).toList();
    }
}
