package com.xinfei.orders.manager.service.impl;

import com.xinfei.orders.base.mapper.OrdersDispatchMapper;
import com.xinfei.orders.base.mapper.OrdersSeizeMapper;
import com.xinfei.orders.base.utils.RedisUtils;
import com.xinfei.orders.manager.service.ISeizeDispatchService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

import static com.xinfei.orders.base.constants.RedisConstants.RedisKey.ORDERS_RESOURCE_STOCK;

@Service
public class SeizeDispatchServiceImpl implements ISeizeDispatchService {


    @Resource
    private RedisTemplate redisTemplate;


    @Resource
    private OrdersSeizeMapper ordersSeizeMapper;
    @Resource
    private OrdersDispatchMapper ordersDispatchMapper;


    @Override
    public void clearSeizeDispatchPool(String cityCode, Long id) {
        String resourceStockRedisKey = String.format(ORDERS_RESOURCE_STOCK, RedisUtils.getCityIndex(cityCode));
        ordersDispatchMapper.deleteById(id);
        ordersSeizeMapper.deleteById(id);
        redisTemplate.opsForHash().delete(resourceStockRedisKey, id);
    }

}
