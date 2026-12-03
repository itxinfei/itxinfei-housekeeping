package com.itxinfei.xfjz.orders.dispatch.strategys;

import com.itxinfei.xfjz.common.utils.BeanUtils;
import com.itxinfei.xfjz.common.utils.JsonUtils;
import com.itxinfei.xfjz.orders.base.model.domain.OrdersDispatch;
import com.itxinfei.xfjz.orders.dispatch.enums.DispatchStrategyEnum;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import jakarta.annotation.Resource;

import java.util.List;
import java.util.Set;

@SpringBootTest
@Slf4j
class IDispatchStrategyManagerTest {

    @Resource
    private IDispatchStrategyManager dispatchStrategyManager;

    @Resource
    private RedisTemplate redisTemplate;

    @Test
    public void testZSet() {
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();
        Set set = zSetOperations.rangeByScore("ORDERS:DISPATCH:LIST", 0, 1691774636, 0, 1000);
        List<OrdersDispatch> list = BeanUtils.copyToList(set, OrdersDispatch.class);
        log.info("set : {}", set);

        Long remove = zSetOperations.remove("ORDERS:DISPATCH:LIST", JsonUtils.toJsonStr(list.get(0)));
        log.info("{}",remove);

    }

    @Test
    void get() {
        IDispatchStrategy distanceDispatchStragy = dispatchStrategyManager.get(DispatchStrategyEnum.DISTANCE);
        log.info("distanceDispatchStragy : {}", distanceDispatchStragy);

        IDispatchStrategy evaluationScoreDispatchStrategy = dispatchStrategyManager.get(DispatchStrategyEnum.EVELUATION_SCORE);
        log.info("evaluationScoreDispatchStrategy : {}", evaluationScoreDispatchStrategy);

        IDispatchStrategy leastAcceptOrderDispatchStrategy = dispatchStrategyManager.get(DispatchStrategyEnum.LEAST_ACCEPT_ORDER);
        log.info("leastAcceptOrderDispatchStrategy : {}", leastAcceptOrderDispatchStrategy);


    }

    
}