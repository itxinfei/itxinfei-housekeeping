package com.itxinfei.housekeeping.trade.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.trade.service.SettlementService;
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
 * 退款成功监听（S4-A5，GAP-SET-001）：订单已结算后发生退款，登记待扣回，由结算 Job 聚合成下期负项。
 *
 * <p>与订单侧回写订阅同一交易退款路由，独立队列互不影响；退款成功才触发，退款中/失败忽略。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class SettlementRefundDeductListener {

    @Resource
    private SettlementService settlementService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = MqConstants.Queues.SETTLEMENT_REFUND_DEDUCT),
            exchange = @Exchange(name = MqConstants.Exchanges.TRADE, type = ExchangeTypes.TOPIC),
            key = MqConstants.RoutingKeys.REFUND_UPDATE_STATUS
    ))
    public void listenRefundDeductMsg(String msg) {
        log.info("结算扣回监听收到退款消息 ({}) -> {}", MqConstants.Queues.SETTLEMENT_REFUND_DEDUCT, msg);
        List<TradeStatusMsg> msgList = JSONUtil.toBean(msg, new TypeReference<List<TradeStatusMsg>>() {
        }, false);
        if (CollUtil.isEmpty(msgList)) {
            return;
        }

        msgList.forEach(m -> {
            if (!RefundStatusEnum.SUCCESS.getCode().equals(m.getStatusCode())) {
                return;
            }
            if (m.getProductOrderNo() == null) {
                return;
            }
            try {
                settlementService.registerSettledRefund(m.getProductOrderNo(), m.getRefundNo());
            } catch (Exception e) {
                log.error("登记退款扣回失败，订单号={}, 退款单号={}", m.getProductOrderNo(), m.getRefundNo(), e);
            }
        });
    }
}
