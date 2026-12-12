package com.itxinfei.housekeeping.orders.manager.controller.worker;



import com.itxinfei.housekeeping.mvc.utils.UserContext;

import com.itxinfei.housekeeping.orders.manager.model.dto.request.*;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersServeDetailResDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersServeListResDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersServeResDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersServeStatusNumResDTO;

import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



@RestController("orders-worker")

@Tag(name = "服务端-服务单相关接口")

@RequestMapping("/worker")

public class WorkerOrdersServeController {



    @Resource

    private IOrdersServeManagerService ordersServeManagerService;

    

    @GetMapping("/queryForList")

    @Operation(summary = "服务单列表，提供给服务端")

    @Parameters({@Parameter(name = "serveStatus", description = "服务状态，0：待分配，1：待服务，2：服务中，3：服务完成，4：已取消，5：被退单", required = true), @Parameter(name = "sortBy", description = "排序字段", required = true)})

    public OrdersServeListResDTO queryForList(@RequestParam(value = "serveStatus",required = false) Integer serveStatus, @RequestParam(value = "sortBy",required = false) Long sortBy) {

        List<OrdersServeResDTO> ordersServeResDTOS = ordersServeManagerService.queryForList(UserContext.currentUserId(), serveStatus, sortBy);

        return new OrdersServeListResDTO(ordersServeResDTOS);

    }



    @DeleteMapping("/serve/{id}")

    @Operation(summary = "服务端删除服务")

    @Parameters({@Parameter(name = "id", description = "服务单id", required = true)})

    public void serveDelete(@PathVariable("id") Long id) {

        ordersServeManagerService.deleteServe(id, UserContext.currentUserId(), UserContext.currentUser().getUserType());

    }



    @PostMapping("/start")

    @Operation(summary = "服务端开始服务")

    public void serveStart(@Validated @RequestBody ServeStartReqDTO serveStartReqDTO) {

        ordersServeManagerService.serveStart(serveStartReqDTO, UserContext.currentUserId());

    }



    @PostMapping("/finish")

    @Operation(summary = "服务端完成服务")

    public void serveFinish(@Validated @RequestBody ServeFinishedReqDTO serveFinishedReqDTO) {

        ordersServeManagerService.serveFinished(serveFinishedReqDTO, UserContext.currentUserId(), UserContext.currentUser().getUserType());

    }



    @PostMapping("/cancel")

    @Operation(summary = "取消服务")

    public void cancel(@RequestBody @Validated OrderServeCancelReqDTO orderServeCancelReqDTO) {

        ordersServeManagerService.cancelByProvider(orderServeCancelReqDTO, UserContext.currentUserId());

    }

    @GetMapping("/{id}")

    @Operation(summary = "获取服务单详情")

    @Parameters({@Parameter(name = "id", description = "服务单id", required = true)})

    public OrdersServeDetailResDTO getDetail(@PathVariable("id") Long id) {

        return ordersServeManagerService.getDetail(id, UserContext.currentUserId());

    }



    @GetMapping("/status/num")

    @Operation(summary = "服务端服务单状态数量,只统计待分配、待服务、待完成三种状态的订单")

    public OrdersServeStatusNumResDTO countServeStatusNum() {

        return ordersServeManagerService.countServeStatusNum(UserContext.currentUserId());

    }

}

