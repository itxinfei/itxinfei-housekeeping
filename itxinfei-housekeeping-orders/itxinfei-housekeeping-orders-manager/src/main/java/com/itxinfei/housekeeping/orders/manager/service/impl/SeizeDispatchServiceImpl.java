package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.itxinfei.housekeeping.common.utils.ObjectUtils;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersDispatchMapper;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersSeizeMapper;
import com.itxinfei.housekeeping.orders.base.utils.RedisUtils;
import com.itxinfei.housekeeping.orders.manager.service.ISeizeDispatchService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORDERS_RESOURCE_STOCK;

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
        // 1.清理抢单/派单库记录
        ordersDispatchMapper.deleteById(id);
        ordersSeizeMapper.deleteById(id);
        // 2.释放 Redis 可抢占位；cityCode 为空时遍历各分片 Hash 删除该订单占用（GAP-ORD-002）
        if (ObjectUtils.isNotEmpty(cityCode)) {
            String resourceStockRedisKey = String.format(ORDERS_RESOURCE_STOCK, RedisUtils.getCityIndex(cityCode));
            redisTemplate.opsForHash().delete(resourceStockRedisKey, id);
        } else {
            for (int index = 0; index < 10; index++) {
                String resourceStockRedisKey = String.format(ORDERS_RESOURCE_STOCK, index);
                redisTemplate.opsForHash().delete(resourceStockRedisKey, id);
            }
        }
    }

}
