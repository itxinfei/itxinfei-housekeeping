package com.itxinfei.xfjz.orders.manager.service;

import com.itxinfei.xfjz.api.orders.OrdersApi;
import com.itxinfei.xfjz.api.orders.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.xfjz.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.xfjz.common.model.PageResult;
import com.itxinfei.xfjz.common.utils.DateUtils;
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
