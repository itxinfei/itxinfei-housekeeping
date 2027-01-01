//package com.itxinfei.housekeeping.orders.manager.handler;
//
//import com.itxinfei.housekeeping.api.customer.ServeProviderApi;
//import com.itxinfei.housekeeping.canal.listeners.AbstractCanalRabbitMqMsgListener;
//import com.itxinfei.housekeeping.common.utils.BeanUtils;
//import com.itxinfei.housekeeping.es.core.ElasticSearchTemplate;
//import com.itxinfei.housekeeping.orders.base.model.domain.ServeProviderInfo;
//import com.itxinfei.housekeeping.orders.base.model.domain.ServeProviderSync;
//import com.itxinfei.housekeeping.orders.base.utils.RedisUtils;
//import com.itxinfei.housekeeping.orders.manager.constants.EsIndex;
//import org.springframework.amqp.core.ExchangeTypes;
//import org.springframework.amqp.core.Message;
//import org.springframework.amqp.rabbit.annotation.Exchange;
//import org.springframework.amqp.rabbit.annotation.Queue;
//import org.springframework.amqp.rabbit.annotation.QueueBinding;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Component;
//
//import jakarta.annotation.Resource;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.*;
//
///**
// *
// * 服务提供者服务状态同步类
// * @author itxinfei（心飞为你飞）
// */
//@Component
//public class ServeProviderStateSyncHandler extends AbstractCanalRabbitMqMsgListener<ServeProviderSync> {
//
//    @Resource
//    private ElasticSearchTemplate elasticSearchTemplate;
//
//    @Resource
//    private ServeProviderApi serveProviderApi;
//
//    @Resource
//    private RedisTemplate redisTemplate;
//
//    @RabbitListener(bindings = @QueueBinding(
//            value = @Queue(name = "canal-mq-itxinfei-housekeeping-orders-provider"),
//            exchange = @Exchange(name = "exchange.canal-itxinfei-housekeeping", type = ExchangeTypes.TOPIC),
//            key = "canal-mq-itxinfei-housekeeping-orders-provider"),
//            concurrency = "1"
//    )
//    public void onMessage(Message message) throws Exception {
//        parseMsg(message);
//    }
//
//    @Override
//    public void batchSave(List<ServeProviderSync> data) {
//        List<ServeProviderInfo> serveProviderInfos = BeanUtils.copyToList(data, ServeProviderInfo.class);
//        // 1.同步es
//        elasticSearchTemplate.opsForDoc().batchUpsert(EsIndex.SERVE_PROVIDER_INFO, serveProviderInfos);
//        // 2.同步redis
//        //服务提供者id
//        List<Long> serveProviderIds = data.stream().map(ServeProviderSync::getId).collect(Collectors.toList());
//        //获取服务提供者的城市编码
//        Map<Long, String> serveProviderIdAndCityCodeMap = serveProviderApi.batchCityCode(serveProviderIds);
//
//        data.stream().forEach(serveProviderSync -> {
//            //获取服务提供者的城市编码
//            String cityCode = serveProviderIdAndCityCodeMap.get(serveProviderSync.getId());
//            int index = RedisUtils.getCityIndex(cityCode);
//            // 服务时间状态redisKey
//            String serveProviderStateRedisKey = String.format(SERVE_PROVIDER_STATE, index);
//            Map<String, Object> map = new HashMap<>();
//            // 服务时间列表
//            map.put(serveProviderSync.getId() + "_times", serveProviderSync.getServeTimes());
//            // 服务数量
//            map.put(serveProviderSync.getId() + "_num", serveProviderSync.getAcceptanceNum());
//            //写入redis
//            redisTemplate.opsForHash().putAll(serveProviderStateRedisKey, map);
//        });
//    }
//
//    @Override
//    public void batchDelete(List<Long> ids) {
//    }
//}
