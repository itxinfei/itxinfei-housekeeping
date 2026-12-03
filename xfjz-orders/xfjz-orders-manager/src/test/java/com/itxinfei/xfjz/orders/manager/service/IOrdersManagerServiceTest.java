package com.itxinfei.xfjz.orders.manager.service;



import com.itxinfei.xfjz.api.orders.dto.response.OrderResDTO;

import com.itxinfei.xfjz.common.constants.UserType;

import com.itxinfei.xfjz.common.model.CurrentUserInfo;

import com.itxinfei.xfjz.common.model.PageResult;

import com.itxinfei.xfjz.common.model.dto.PageQueryDTO;

import com.itxinfei.xfjz.common.utils.BeanUtils;

import com.itxinfei.xfjz.common.utils.HttpUtils;

import com.itxinfei.xfjz.common.utils.ObjectUtils;

import com.itxinfei.xfjz.mvc.utils.UserContext;

import com.itxinfei.xfjz.mysql.utils.PageHelperUtils;

import com.itxinfei.xfjz.orders.base.config.OrderStateMachine;

import com.itxinfei.xfjz.orders.base.enums.OrderStatusChangeEventEnum;

import com.itxinfei.xfjz.orders.base.enums.OrderStatusEnum;

import com.itxinfei.xfjz.orders.base.mapper.BreachRecordMapper;

import com.itxinfei.xfjz.orders.base.mapper.OrdersMapper;

import com.itxinfei.xfjz.orders.base.mapper.OrdersServeMapper;

import com.itxinfei.xfjz.orders.base.model.domain.BreachRecord;

import com.itxinfei.xfjz.orders.base.model.domain.Orders;

import com.itxinfei.xfjz.orders.base.model.domain.OrdersServe;

import com.itxinfei.xfjz.orders.manager.model.dto.OrderCancelDTO;

import com.itxinfei.xfjz.orders.manager.model.dto.request.PlaceOrderReqDTO;

import com.itxinfei.xfjz.orders.manager.model.dto.response.PlaceOrderResDTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.extern.slf4j.Slf4j;

import org.junit.jupiter.api.AfterAll;

import org.junit.jupiter.api.BeforeAll;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import java.util.List;



@SpringBootTest

@Slf4j

class IOrdersManagerServiceTest {



    @Resource

    private IOrdersManagerService ordersManagerService;

    @Resource

    private OrderStateMachine orderStateMachine;



    @Resource

    private OrdersMapper ordersMapper;



    @Resource

    private OrdersServeMapper ordersServeMapper;







    @BeforeAll

    public static void setUp() {

        CurrentUserInfo currentUserInfo = new CurrentUserInfo(1695339358949949440L, null, null, UserType.OPERATION);

        UserContext.set(currentUserInfo);

    }



    @AfterAll

    public static void tearDown() throws Exception {

        UserContext.clear();

    }



    @Test

    void cancel() {

        OrderCancelDTO orderCancelDTO = new OrderCancelDTO();

        orderCancelDTO.setId(2309200000000000688L);

        orderCancelDTO.setCancelReason("123455");

        orderCancelDTO.setCurrentUserId(1695339358949949440L);

        orderCancelDTO.setCurrentUserName("");

        orderCancelDTO.setCurrentUserType(UserType.C_USER);



        ordersManagerService.cancel(orderCancelDTO);

    }



    @Test

    void hide() {

        ordersManagerService.hide(1688799083319300096L, 1, 1678652825949913088L);

    }



    @Test

    public void testGetDetail() {

        OrderResDTO detail = ordersManagerService.getDetail(2023082500000000053L);

        log.info("detail:{}", detail);

    }



}