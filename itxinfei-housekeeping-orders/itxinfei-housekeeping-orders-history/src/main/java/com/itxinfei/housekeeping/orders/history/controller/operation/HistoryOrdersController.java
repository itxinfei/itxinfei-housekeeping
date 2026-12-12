package com.itxinfei.housekeeping.orders.history.controller.operation;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersPageQueryReqDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersDetailResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersPageResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersServeDetailResDTO;

import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@Tag(name = "运营端-历史订单相关接口")

@RestController("operationHistoryOrdersController")

@RequestMapping("/operation/orders")

public class HistoryOrdersController {



    @Resource

    private IHistoryOrdersService historyOrdersService;



    @GetMapping("/page")

    @Operation(summary = "运营端分页查询订单列表")

    public PageResult<HistoryOrdersPageResDTO> queryForPage(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO) {

        return historyOrdersService.queryForPage(historyOrdersPageQueryReqDTO);

    }



    @GetMapping("/export")
    @Operation(summary = "运营端导出订单明细（OP-ORD-005，单次 ≤10000 条）")
    public void exportOrders(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO, HttpServletResponse response) throws IOException {
        historyOrdersService.exportOrders(historyOrdersPageQueryReqDTO, response);
    }


    @GetMapping("/{id}")

    @Operation(summary = "查询订单明细")

    @Parameter(name = "id", description = "订单id", required = true)

    public HistoryOrdersDetailResDTO queryById(@PathVariable(name = "id") Long id) {

        return historyOrdersService.getDetailById(id);

    }

}

