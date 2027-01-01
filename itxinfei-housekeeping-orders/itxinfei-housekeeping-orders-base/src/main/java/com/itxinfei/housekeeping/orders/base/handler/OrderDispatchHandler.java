package com.itxinfei.housekeeping.orders.base.handler;

import cn.hutool.db.DbRuntimeException;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderSnapshotDTO;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderUpdateStatusDTO;
import com.itxinfei.housekeeping.orders.base.service.IOrdersCommonService;
import com.itxinfei.housekeeping.statemachine.core.StatusChangeEvent;
import com.itxinfei.housekeeping.statemachine.core.StatusChangeHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 订单派送处理器
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/8/17 18:08
 **/
@Slf4j
@Component("order_dispatch")
public class OrderDispatchHandler implements StatusChangeHandler<OrderSnapshotDTO> {
    @Resource
    private IOrdersCommonService ordersService;

    /**
     * 订单派送处理逻辑
     *
     * @param bizId   业务id
     * @param bizSnapshot 快照
     */
    @Override
    public void handler(String bizId, StatusChangeEvent statusChangeEventEnum, OrderSnapshotDTO bizSnapshot) {
        log.info("派送事件处理逻辑开始，订单号：{}", bizId);
        // 修改订单状态
        OrderUpdateStatusDTO orderUpdateStatusDTO = OrderUpdateStatusDTO.builder().id(Long.valueOf(bizId))
                .originStatus(OrderStatusEnum.DISPATCHING.getStatus())
                .targetStatus(OrderStatusEnum.NO_SERVE.getStatus())
                .build();
        int result = ordersService.updateStatus(orderUpdateStatusDTO);
        if (result <= 0) {
            throw new DbRuntimeException("派送事件处理失败");
        }
    }
}
