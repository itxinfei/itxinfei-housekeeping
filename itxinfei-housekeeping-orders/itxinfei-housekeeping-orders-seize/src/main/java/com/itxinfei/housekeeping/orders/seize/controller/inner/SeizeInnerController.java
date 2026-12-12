package com.itxinfei.housekeeping.orders.seize.controller.inner;



import com.itxinfei.housekeeping.api.orders.OrdersSeizeApi;

import com.itxinfei.housekeeping.api.orders.dto.request.OrderSeizeReqDTO;

import com.itxinfei.housekeeping.orders.seize.service.IOrdersSeizeService;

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



    @Override

    @Operation(summary = "运营人工指派服务者接口")

    @PostMapping("/manual-assign")

    public void manualAssign(@RequestBody OrderSeizeReqDTO orderSeizeReqDTO) {

        // 人工指派：走同一抢单核心校验（认证/准入/时段冲突/接单上限/Lua 扣库存），isMatchine=false 标记人工来源

        ordersSeizeService.seize(orderSeizeReqDTO.getSeizeId(), orderSeizeReqDTO.getServeProviderId(), orderSeizeReqDTO.getServeProviderType(), false);

    }



}
