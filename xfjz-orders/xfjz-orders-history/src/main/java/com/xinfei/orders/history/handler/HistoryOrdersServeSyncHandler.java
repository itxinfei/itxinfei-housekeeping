package com.xinfei.orders.history.handler;

import com.xinfei.canal.listeners.AbstractCanalRabbitMqMsgListener;
import com.xinfei.orders.history.model.domain.HistoryOrders;
import com.xinfei.orders.history.model.domain.HistoryOrdersServe;
import com.xinfei.orders.history.model.domain.HistoryOrdersServeSync;
import com.xinfei.orders.history.service.IHistoryOrdersServeService;
import com.xinfei.orders.history.service.IHistoryOrdersServeSyncService;
import com.xinfei.orders.history.service.IHistoryOrdersService;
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
            value = @Queue(name = "canal-mq-xfjz-orders-serve-history",durable = "true"),
            exchange = @Exchange(name = "exchange.canal-xfjz", type = ExchangeTypes.TOPIC),
            key = "canal-mq-xfjz-orders-serve-history"),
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
