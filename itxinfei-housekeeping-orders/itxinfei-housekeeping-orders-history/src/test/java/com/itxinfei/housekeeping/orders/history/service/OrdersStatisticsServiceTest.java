package com.itxinfei.housekeeping.orders.history.service;

import com.itxinfei.housekeeping.orders.history.model.dto.response.OperationHomePageResDTO;
import org.apache.catalina.connector.Response;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrdersStatisticsServiceTest {
    @Resource
    private OrdersStatisticsService ordersStatisticsService;


    @Test
    void test(){
        OperationHomePageResDTO operationHomePageResDTO = ordersStatisticsService.homePage(LocalDateTime.now().plusDays(-2), LocalDateTime.now().plusDays(2));
        System.out.println(operationHomePageResDTO);
    }

    @Test
    void test01() throws IOException {
        ordersStatisticsService.downloadStatistics(LocalDateTime.now().plusDays(-2), LocalDateTime.now().plusDays(2));

    }
}