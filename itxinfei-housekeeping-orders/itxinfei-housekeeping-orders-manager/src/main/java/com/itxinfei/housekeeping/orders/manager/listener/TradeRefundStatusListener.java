package com.itxinfei.housekeeping.orders.manager.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.orders.base.enums.OrderRefundStatusEnum;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 监听退款结果消息，把退款终态（成功/失败）回写到订单
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class TradeRefundStatusListener {

    @Resource
    private IOrdersCreateService ordersCreateService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = MqConstants.Queues.ORDERS_REFUND_UPDATE_STATUS),
            exchange = @Exchange(name = MqConstants.Exchanges.TRADE, type = ExchangeTypes.TOPIC),
            key = MqConstants.RoutingKeys.REFUND_UPDATE_STATUS
    ))
    public void listenTradeRefundStatusMsg(String msg) {
        log.info("接收到退款结果状态的消息 ({})-> {}", MqConstants.Queues.ORDERS_REFUND_UPDATE_STATUS, msg);
        List<TradeStatusMsg> msgList = JSONUtil.toBean(msg, new TypeReference<List<TradeStatusMsg>>() {
        }, false);
        if (CollUtil.isEmpty(msgList)) {
            return;
        }

        msgList.forEach(m -> {
            // 仅终态回写：退款成功 / 退款失败；退款中保持原状态
            Integer targetStatus = null;
            if (RefundStatusEnum.SUCCESS.getCode().equals(m.getStatusCode())) {
                targetStatus = OrderRefundStatusEnum.REFUND_SUCCESS.getStatus();
            } else if (RefundStatusEnum.FAIL.getCode().equals(m.getStatusCode())) {
                targetStatus = OrderRefundStatusEnum.REFUND_FAIL.getStatus();
            }
            if (targetStatus == null) {
                return;
            }
            try {
                ordersCreateService.updateRefundStatus(m.getProductOrderNo(), targetStatus, null, m.getRefundNo());
            } catch (Exception e) {
                log.error("回写退款状态失败，订单号={}, 退款单号={}, 状态={}", m.getProductOrderNo(), m.getRefundNo(), m.getStatusCode(), e);
            }
        });
    }
}
