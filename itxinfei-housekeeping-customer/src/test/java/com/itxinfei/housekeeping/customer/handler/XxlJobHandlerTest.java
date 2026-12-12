package com.itxinfei.housekeeping.customer.handler;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
public class XxlJobHandlerTest {

    @Resource
    private XxlJobHandler xxlJobHandler;

    @Test
    void rabbitmqErrorMsgPullAndResend() {
        xxlJobHandler.rabbitmqErrorMsgPullAndResend();
    }
}