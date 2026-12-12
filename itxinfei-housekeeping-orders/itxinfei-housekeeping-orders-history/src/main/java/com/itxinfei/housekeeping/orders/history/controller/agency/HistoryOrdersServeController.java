package com.itxinfei.housekeeping.orders.history.controller.agency;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersServePageQueryReqDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersServeDetailResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersServeResDTO;

import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersServeService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



@RestController("agencyHistoryOrdersServeController")

@RequestMapping("/agency/orders")

@Tag(name = "机构端-历史订单相关接口")

public class HistoryOrdersServeController {



    @Resource

    private IHistoryOrdersServeService historyOrdersServeService;



    @GetMapping("/page")

    @Operation(summary = "分页查询机构端历史订单")

    public PageResult<HistoryOrdersServeResDTO> queryForPage(HistoryOrdersServePageQueryReqDTO historyOrdersServePageQueryReqDTO) {

        return historyOrdersServeService.queryForPage(historyOrdersServePageQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "获取订单详情")

    @Parameter(name = "id", description = "服务单id", required = true)

    public HistoryOrdersServeDetailResDTO getDetail(@PathVariable(value = "id",required = false) Long id) {

        return historyOrdersServeService.queryDetailById(id);

    }



}

