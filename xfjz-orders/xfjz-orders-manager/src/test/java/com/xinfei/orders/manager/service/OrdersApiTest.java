package com.xinfei.orders.manager.service;

import com.xinfei.api.orders.OrdersApi;
import com.xinfei.api.orders.dto.request.OrderPageQueryReqDTO;
import com.xinfei.api.orders.dto.response.OrderSimpleResDTO;
import com.xinfei.common.model.PageResult;
import com.xinfei.common.utils.DateUtils;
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
