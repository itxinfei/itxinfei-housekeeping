package com.xinfei.orders.seize.controller.inner;



import com.xinfei.api.orders.OrdersSeizeApi;

import com.xinfei.api.orders.dto.request.OrderSeizeReqDTO;

import com.xinfei.orders.seize.service.IOrdersSeizeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



@RestController

@Tag(name = "抢单内部相关接口")

@Slf4j

@RequestMapping("/inner/seize")

public class SeizeInnerController implements OrdersSeizeApi {



    @Resource

    private IOrdersSeizeService ordersSeizeService;



    @Override

    @Operation(summary = "机器抢单接口")

    @PostMapping

    public void machineSeize(@RequestBody OrderSeizeReqDTO orderSeizeReqDTO) {

        ordersSeizeService.seize(orderSeizeReqDTO.getSeizeId(), orderSeizeReqDTO.getServeProviderId(), orderSeizeReqDTO.getServeProviderType(), true);

    }

}

