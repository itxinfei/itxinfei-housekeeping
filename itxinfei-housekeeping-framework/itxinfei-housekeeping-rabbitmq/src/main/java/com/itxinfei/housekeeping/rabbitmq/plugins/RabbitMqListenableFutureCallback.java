package com.itxinfei.housekeeping.rabbitmq.plugins;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.itxinfei.housekeeping.common.utils.DateUtils;
import com.itxinfei.housekeeping.rabbitmq.dao.FailMsgDao;
import lombok.Builder;
import org.springframework.amqp.rabbit.connection.CorrelationData;

import java.util.function.BiConsumer;

/**
 * @author itxinfei（心飞为你飞）
 */
@Builder
public class RabbitMqListenableFutureCallback implements BiConsumer<CorrelationData.Confirm, Throwable> {

    //记录失败消息service
    private FailMsgDao failMsgDao;

    private String exchange;
    private String routingKey;
    private String msg;
    private Long msgId;
    private Integer delay;

    //是否是失败消息
    private boolean isFailMsg=false;

    @Override
    public void accept(CorrelationData.Confirm result, Throwable ex) {
        if (ex != null) {
            onFailure(ex);
        } else {
            onSuccess(result);
        }
    }

    private void onFailure(Throwable ex) {
        if(failMsgDao == null) {
            return;
        }
        failMsgDao.save(msgId, exchange, routingKey, msg, delay, DateUtils.getCurrentTime() + 10, ExceptionUtil.getMessage(ex));
    }

    private void onSuccess(CorrelationData.Confirm result) {
        if(failMsgDao == null){
            return;
        }
        if(!result.isAck()){
            // 执行失败保存失败信息，如果已经存在保存信息，如果不在信息信息
            failMsgDao.save(msgId, exchange, routingKey, msg, delay,DateUtils.getCurrentTime() + 10, "MQ回复nack");
        }else if(isFailMsg && msgId != null){
            // 如果发送的是失败消息，当收到ack需要从fail_msg删除该消息
            failMsgDao.removeById(msgId);
        }
    }
}
