package com.itxinfei.housekeeping.orders.history.controller.consumer;



import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersListQueryReqDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersDetailResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersListResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersPageResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersServeDetailResDTO;

import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



@Tag(name = "用户端-历史订单相关接口")

@RestController("consumerHistoryOrdersController")

@RequestMapping("/consumer/orders")

public class HistoryOrdersController {



    @Resource

    private IHistoryOrdersService historyOrdersService;



    @Operation(summary = "滚动式查询订单id列表")

    @GetMapping("/list")

    public List<HistoryOrdersListResDTO> queryForList(HistoryOrdersListQueryReqDTO historyOrdersListQueryReqDTO) {

        return historyOrdersService.queryUserOrderForList(historyOrdersListQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "查询订单明细")

    @Parameter(name = "id", description = "订单id", required = true)

    public HistoryOrdersDetailResDTO queryById(@PathVariable(name = "id") Long id) {

        return historyOrdersService.getDetailById(id);

    }



}

