package com.itxinfei.housekeeping.orders.history.controller.inner;



import com.itxinfei.housekeeping.api.orders.OrdersHistoryApi;

import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersServeService;

import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



@Tag(name = "用户端-历史订单相关接口")

@RestController("innerHistoryOrdersController")

@RequestMapping("/inner/orders")

public class OrdersHistoryInnerController implements OrdersHistoryApi {



    @Resource

    private IHistoryOrdersService historyOrdersService;



    @Resource

    private IHistoryOrdersServeService historyOrdersServeService;



    @Override

    @GetMapping("/batchGetSyncedOrdersIds")

    public List<Long> batchGetSyncedOrdersIds(@RequestParam("ids") List<Long> ids) {

        return historyOrdersService.queryExistIdsByIds(ids);

    }



    @Override

    @GetMapping("/batchGetSyncedOrdersServeIds")

    public List<Long> batchGetSyncedOrdersServeIds(@RequestParam("ids") List<Long> ids) {

        return historyOrdersServeService.queryExistIdsByIds(ids);

    }

}

