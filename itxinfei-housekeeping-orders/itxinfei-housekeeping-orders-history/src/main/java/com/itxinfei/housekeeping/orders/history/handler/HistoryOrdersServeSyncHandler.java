package com.itxinfei.housekeeping.orders.history.handler;

import com.itxinfei.housekeeping.canal.listeners.AbstractCanalRabbitMqMsgListener;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrders;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrdersServe;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrdersServeSync;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersServeService;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersServeSyncService;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersService;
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
public class HistoryOrdersServeSyncHandler extends AbstractCanalRabbitMqMsgListener<HistoryOrdersServeSync> {

    @Resource
    private IHistoryOrdersServeSyncService historyOrdersServeSyncService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "canal-mq-itxinfei-housekeeping-orders-serve-history",durable = "true"),
            exchange = @Exchange(name = "exchange.canal-itxinfei-housekeeping", type = ExchangeTypes.TOPIC),
            key = "canal-mq-itxinfei-housekeeping-orders-serve-history"),
            concurrency = "1"
    )
    public void onMessage(Message message) throws Exception {
        parseMsg(message);
    }

    @Override
    public void batchSave(List<HistoryOrdersServeSync> historyOrdersServeSyncs) {
        historyOrdersServeSyncService.saveOrUpdateBatch(historyOrdersServeSyncs);
    }

    @Override
    public void batchDelete(List<Long> ids) {

    }
}
