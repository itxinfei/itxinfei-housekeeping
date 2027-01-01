package com.itxinfei.housekeeping.orders.manager.strategy.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.itxinfei.housekeeping.api.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.orders.base.config.OrderStateMachine;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusChangeEventEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersCanceled;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersRefund;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderSnapshotDTO;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.manager.handler.OrdersHandler;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCanceledService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersRefundService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;
import com.itxinfei.housekeeping.orders.manager.service.ISeizeDispatchService;
import com.itxinfei.housekeeping.orders.manager.strategy.OrderCancelStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 普通用户对待服务状态订单取消
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/8/7 17:10
 **/
@Component("1:NO_SERVE")
public class CommonUserNoServeOrderCancelStrategy implements OrderCancelStrategy {
    @Resource
    private OrderStateMachine orderStateMachine;
    @Resource
    private IOrdersServeManagerService ordersServeManagerService;
    @Resource
    private IOrdersCanceledService ordersCanceledService;
    @Resource
    private IOrdersRefundService ordersRefundService;
    @Resource
    private OrdersHandler ordersHandler;
    @Resource
    private ISeizeDispatchService seizeDispatchService;
    @Resource
    private OrdersBaseConfigReader configReader;
    /**
     * 订单取消
     *
     * @param orderCancelDTO 订单取消模型
     */
    @Override
    @Transactional
    public void cancel(OrderCancelDTO orderCancelDTO) {
        //校验是否为本人操作
        if (ObjectUtil.notEqual(orderCancelDTO.getUserId(), orderCancelDTO.getCurrentUserId())) {
            throw new ForbiddenOperationException("非本人操作");
        }

        //2.校验当前时间距预约时间是否满足免费取消截止时长（读参数中心 order.cancel.userFreeBeforeMinutes，默认 120 分钟）
        int freeBeforeMinutes = configReader.getInt("order.cancel.userFreeBeforeMinutes", orderCancelDTO.getCityCode(), 120);
        long between = LocalDateTimeUtil.between(LocalDateTime.now(), orderCancelDTO.getServeStartTime(), ChronoUnit.MINUTES);
        if (between < freeBeforeMinutes) {
            throw new ForbiddenOperationException("离预约时间不足" + freeBeforeMinutes + "分钟，请联系客服取消");
        }

        //3.状态机更新订单状态
        OrderSnapshotDTO orderSnapshotDTO = OrderSnapshotDTO.builder()
                .refundStatus(RefundStatusEnum.SENDING.getCode())
                .cancellerId(orderCancelDTO.getCurrentUserId())
                .cancelerName(orderCancelDTO.getCurrentUserName())
                .cancellerType(orderCancelDTO.getCurrentUserType())
                .cancelReason(orderCancelDTO.getCancelReason())
                .cancelTime(LocalDateTime.now())
                .build();

        //3.保存订单取消记录
        OrdersCanceled ordersCanceled = BeanUtil.toBean(orderSnapshotDTO, OrdersCanceled.class);
        ordersCanceled.setId(orderCancelDTO.getId());
        ordersCanceledService.save(ordersCanceled);

        //4.订单状态变更
        orderStateMachine.changeStatus(orderCancelDTO.getUserId(), orderCancelDTO.getId().toString(), OrderStatusChangeEventEnum.CLOSE_NO_SERVE_ORDER, orderSnapshotDTO);

        //5.取消服务单
        ordersServeManagerService.cancelByUserAndOperation(orderCancelDTO.getId());

        //6.存入退款表，定时任务扫描进行退款
        OrdersRefund ordersRefund = new OrdersRefund();
        ordersRefund.setId(orderCancelDTO.getId());
        ordersRefund.setTradingOrderNo(orderCancelDTO.getTradingOrderNo());
        ordersRefund.setRealPayAmount(orderCancelDTO.getRealPayAmount());
        ordersRefundService.save(ordersRefund);

        //7.清理抢派单池占用（GAP-ORD-002）
        seizeDispatchService.clearSeizeDispatchPool(orderCancelDTO.getCityCode(), orderCancelDTO.getId());

        //新启动一个线程请求退款
        ordersHandler.requestRefundNewThread(orderCancelDTO.getId());
    }
}
