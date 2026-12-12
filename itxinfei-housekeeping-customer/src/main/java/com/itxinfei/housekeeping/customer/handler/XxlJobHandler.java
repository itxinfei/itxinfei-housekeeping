package com.itxinfei.housekeeping.customer.handler;

import com.itxinfei.housekeeping.customer.service.ICommonUserCancelApplyService;

import com.itxinfei.housekeeping.rabbitmq.plugins.ErrorMessageRecoverer;
import com.itxinfei.housekeeping.rabbitmq.plugins.RabbitMqResender;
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

    @Resource
    private ICommonUserCancelApplyService commonUserCancelApplyService;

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

    /**
     * 账号注销到期执行（CU-AUTH-002：冷静期满自动注销）
     */
    @XxlJob("cancelCommonUserJob")
    public void cancelCommonUserJob(){
        commonUserCancelApplyService.executeCanceled();
    }

}
