package com.itxinfei.housekeeping.orders.seize.controller.agency;



import com.itxinfei.housekeeping.mvc.utils.UserContext;

import com.itxinfei.housekeeping.orders.seize.model.dto.request.OrdersSeizeReqDTO;

import com.itxinfei.housekeeping.orders.seize.model.dto.request.OrdersSerizeListReqDTO;

import com.itxinfei.housekeeping.orders.seize.model.dto.response.OrdersSeizeListResDTO;

import com.itxinfei.housekeeping.orders.seize.service.IOrdersSeizeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



@RestController

@Tag(name = "机构端 - 抢单相关接口")

@RequestMapping("/agency")

@Slf4j

public class AgencyOrdersSeizeController {



    @Resource

    private IOrdersSeizeService ordersSeizeService;





    @GetMapping("")

    @Operation(summary = "机构端抢单列表")

    public OrdersSeizeListResDTO queryForList(OrdersSerizeListReqDTO ordersSerizeListReqDTO) {

        return ordersSeizeService.queryForList(ordersSerizeListReqDTO);

    }



    @PostMapping("")

    @Operation(summary = "机构端抢单")

    public void seize(@RequestBody OrdersSeizeReqDTO ordersSeizeReqDTO) {

        ordersSeizeService.seize(ordersSeizeReqDTO.getId(), UserContext.currentUserId(), UserContext.currentUser().getUserType(), false);

    }

}

