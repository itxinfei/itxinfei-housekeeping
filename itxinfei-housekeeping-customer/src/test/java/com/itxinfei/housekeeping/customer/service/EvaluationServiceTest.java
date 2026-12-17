package com.itxinfei.housekeeping.customer.service;

import com.itxinfei.housekeeping.customer.properties.EvaluationProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class EvaluationServiceTest {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EvaluationServiceTest.class);
    @Resource
    private EvaluationProperties evaluationProperties;
    @Resource
    private EvaluationService evaluationService;

    @Test
    void test01(){
        String serveItemTargetTypeId = evaluationProperties.getServeItem().getTargetTypeId();
        log.info("{}", serveItemTargetTypeId);

        String serveProviderTargetTypeId = evaluationProperties.getServeProvider().getTargetTypeId();
        log.info("{}", serveProviderTargetTypeId);
    }

    @Test
    void queryServeProviderScoreByOrdersId(){
        List<Long> ids=new ArrayList<>();
        ids.add(2309070000000000526L);
        ids.add(2309070000000000527L);
        Map<String, Double> stringDoubleMap = evaluationService.queryServeProviderScoreByOrdersId(ids);
        log.info("{}", stringDoubleMap);
    }
}
