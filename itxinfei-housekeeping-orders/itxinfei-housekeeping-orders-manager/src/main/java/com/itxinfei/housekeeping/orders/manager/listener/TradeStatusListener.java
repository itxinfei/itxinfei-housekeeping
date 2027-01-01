package com.itxinfei.housekeeping.orders.manager.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.orders.base.constants.OrderConstants.PRODUCT_APP_ID;

/**
 * 监听mq消息，接收支付结果
 *
 * @author itxinfei（心飞为你飞）
 **/
@Slf4j
@Component
public class TradeStatusListener {
    @Resource
    private IOrdersCreateService ordersCreateService;

    /**
     * 更新支付结果
     * 支付成功
     *
     * @param msg 消息
     */
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = MqConstants.Queues.ORDERS_TRADE_UPDATE_STATUS),
            exchange = @Exchange(name = MqConstants.Exchanges.TRADE, type = ExchangeTypes.TOPIC),
            key = MqConstants.RoutingKeys.TRADE_UPDATE_STATUS
    ))
    public void listenTradeUpdatePayStatusMsg(String msg) {
        log.info("接收到支付结果状态的消息 ({})-> {}", MqConstants.Queues.ORDERS_TRADE_UPDATE_STATUS, msg);
        List<TradeStatusMsg> tradeStatusMsgList = JSONUtil.toBean(msg, new TypeReference<List<TradeStatusMsg>>() {
        }, false);

        // 只处理上门维修服务的订单；按交易状态分流：已付款走支付成功，取消订单/付款失败走取消分支
        List<TradeStatusMsg> validMsgList = tradeStatusMsgList.stream()
                .filter(v -> PRODUCT_APP_ID.equals(v.getProductAppId()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(validMsgList)) {
            return;
        }

        validMsgList.forEach(m -> {
            if (TradingStateEnum.YJS.getCode().equals(m.getStatusCode())) {
                ordersCreateService.paySuccess(m);
            } else if (TradingStateEnum.QXDD.getCode().equals(m.getStatusCode())
                    || TradingStateEnum.FKSB.getCode().equals(m.getStatusCode())) {
                ordersCreateService.payCancel(m);
            } else {
                log.info("交易状态 {} 暂不处理，订单号={}", m.getStatusCode(), m.getProductOrderNo());
            }
        });
    }
}
