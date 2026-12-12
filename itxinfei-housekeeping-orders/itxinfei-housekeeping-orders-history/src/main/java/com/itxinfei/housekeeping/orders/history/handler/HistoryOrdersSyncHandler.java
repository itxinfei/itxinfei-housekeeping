package com.itxinfei.housekeeping.orders.history.handler;

import com.itxinfei.housekeeping.canal.listeners.AbstractCanalRabbitMqMsgListener;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrdersSync;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersSyncService;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

@Component
public class HistoryOrdersSyncHandler extends AbstractCanalRabbitMqMsgListener<HistoryOrdersSync> {

    @Resource
    private IHistoryOrdersSyncService historyOrdersSyncService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "canal-mq-itxinfei-housekeeping-orders-history", durable = "true"),
            exchange = @Exchange(name = "exchange.canal-itxinfei-housekeeping", type = ExchangeTypes.TOPIC),
            key = "canal-mq-itxinfei-housekeeping-orders-history"),
            concurrency = "1"
    )
    public void onMessage(Message message) throws Exception {
        parseMsg(message);
    }

    @Override
    public void batchSave(List<HistoryOrdersSync> historyOrdersSyncs) {
        historyOrdersSyncService.saveOrUpdateBatch(historyOrdersSyncs);
    }

    @Override
    public void batchDelete(List<Long> ids) {

    }
}
