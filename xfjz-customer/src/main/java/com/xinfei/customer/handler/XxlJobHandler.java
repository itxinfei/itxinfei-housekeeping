package com.xinfei.customer.handler;

import com.xinfei.rabbitmq.plugins.ErrorMessageRecoverer;
import com.xinfei.rabbitmq.plugins.RabbitMqResender;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * xxl-job定时任务
 */
@Component
@Slf4j
public class XxlJobHandler {

    @Resource
    private RabbitMqResender rabbitMqResender;

    /**
     * rabbitmq异常消息拉取并重新发回队列
     */
    @XxlJob("rabbitmqErrorMsgPullAndResend")
    public void rabbitmqErrorMsgPullAndResend(){

        log.debug("rabbitmq异常消息重新");
        for (int count = 0; count < 100; count++) {
            try {
                if(!rabbitMqResender.getOneMessageAndProcess()) {
                    break;
                }
            }catch (Exception e){
                log.error("rabbitmq异常消息拉取失败,e:",e);
            }
        }
    }

}
