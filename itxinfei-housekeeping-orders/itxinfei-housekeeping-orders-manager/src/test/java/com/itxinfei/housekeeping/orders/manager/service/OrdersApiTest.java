package com.itxinfei.housekeeping.orders.manager.service;

import com.itxinfei.housekeeping.api.orders.OrdersApi;
import com.itxinfei.housekeeping.api.orders.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;

@SpringBootTest
@Slf4j
public class OrdersApiTest {

    @Resource
    private OrdersApi ordersApi;

    @Test
    public void test() {
        OrderPageQueryReqDTO orderPageQueryReqDTO = new OrderPageQueryReqDTO();
        orderPageQueryReqDTO.setMinCreateTime(DateUtils.now());
//        PageResult<OrderSimpleResDTO> page = ordersApi.operationPageQuery(orderPageQueryReqDTO);
//        log.info("page:{}", page);
    }
}
