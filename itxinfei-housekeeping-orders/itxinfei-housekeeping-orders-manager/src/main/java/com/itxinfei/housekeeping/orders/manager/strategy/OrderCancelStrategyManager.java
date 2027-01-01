package com.itxinfei.housekeeping.orders.manager.strategy;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.itxinfei.housekeeping.api.market.CouponApi;
import com.itxinfei.housekeeping.api.market.PassApi;
import com.itxinfei.housekeeping.api.trade.InsuranceApi;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.strategy.OrderCancelStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class OrderCancelStrategyManager {
    @Resource
    private IOrdersManagerService ordersManagerService;

    @Resource
    private CouponApi couponApi;

    @Resource
    private PassApi passApi;

    @Resource
    private InsuranceApi insuranceApi;

    //key格式：userType+":"+orderStatusEnum，例：1：NO_PAY
    private final Map<String, OrderCancelStrategy> strategyMap = new HashMap<>();

    @PostConstruct
    public void init() {
        Map<String, OrderCancelStrategy> strategies = SpringUtil.getBeansOfType(OrderCancelStrategy.class);
        strategyMap.putAll(strategies);
        log.debug("订单取消策略类初始化到map完成！");
    }

    /**
     * 获取策略实现类
     *
     * @param userType    用户类型
     * @param orderStatus 订单状态
     * @return 策略实现类
     */
    public OrderCancelStrategy getStrategy(Integer userType, Integer orderStatus) {
        String key = userType + ":" + OrderStatusEnum.codeOf(orderStatus).toString();
        return strategyMap.get(key);
    }

    /**
     * 订单取消
     *
     * @param orderCancelDTO 订单取消模型
     */
    public void cancel(OrderCancelDTO orderCancelDTO) {
        Orders orders = ordersManagerService.queryById(orderCancelDTO.getId());
        OrderCancelStrategy strategy = getStrategy(orderCancelDTO.getCurrentUserType(), orders.getOrdersStatus());
        if (ObjectUtil.isEmpty(strategy)) {
            throw new ForbiddenOperationException("不被许可的操作");
        }

        orderCancelDTO.setUserId(orders.getUserId());
        orderCancelDTO.setServeStartTime(orders.getServeStartTime());
        orderCancelDTO.setCityCode(orders.getCityCode());
        orderCancelDTO.setRealPayAmount(orders.getRealPayAmount());
        orderCancelDTO.setTradingOrderNo(orders.getTradingOrderNo());
        orderCancelDTO.setRealServeEndTime(orders.getRealServeEndTime());
        strategy.cancel(orderCancelDTO);
        // 取消成功后回退该单已核销的优惠券（券表按 ordersId 反查；失败仅告警，不回滚取消）
        try {
            couponApi.useBackByOrdersId(orders.getId());
        } catch (Exception e) {
            log.error("[券回退] 订单 {} 取消后回退优惠券失败，需人工兜底", orders.getId(), e);
        }
        // 取消成功后回退该单已核销的次卡次数（失败仅告警，不回滚取消）
        try {
            passApi.backByOrdersId(orders.getId());
        } catch (Exception e) {
            log.error("[次卡回退] 订单 {} 取消后回退次卡失败，需人工兜底", orders.getId(), e);
        }
        // 服务未开始时取消订单，同步退保（需求文档 26 §3.3）；已开始服务的取消不退保
        if (orders.getOrdersStatus() < OrderStatusEnum.SERVING.getStatus()) {
            try {
                insuranceApi.cancel(orders.getId());
            } catch (Exception e) {
                log.error("[退保] 订单 {} 取消后退保失败，需人工兜底", orders.getId(), e);
            }
        }
    }

}