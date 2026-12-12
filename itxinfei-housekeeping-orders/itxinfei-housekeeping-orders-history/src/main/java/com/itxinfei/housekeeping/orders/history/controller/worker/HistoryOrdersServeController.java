package com.itxinfei.housekeeping.orders.history.controller.worker;



import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersServeListQueryReqDTO;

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

import java.util.List;



@RestController("workerHistoryOrdersServeController")

@RequestMapping("/worker/orders")

@Tag(name = "服务端-历史订单相关接口")

public class HistoryOrdersServeController {



    @Resource

    private IHistoryOrdersServeService historyOrdersServeService;



    @Operation(summary = "列表查询服务订单")

    @GetMapping("/list")

    public List<HistoryOrdersServeResDTO> queryForList(HistoryOrdersServeListQueryReqDTO historyOrdersServeListQueryReqDTO) {

        return historyOrdersServeService.queryForList(historyOrdersServeListQueryReqDTO);

    }



    @GetMapping("/{id}")

    @Operation(summary = "获取订单详情")

    @Parameter(name = "id", description = "服务单id", required = true)

    public HistoryOrdersServeDetailResDTO getDetail(@PathVariable(value = "id",required = false) Long id) {

        return historyOrdersServeService.queryDetailById(id);

    }

}

