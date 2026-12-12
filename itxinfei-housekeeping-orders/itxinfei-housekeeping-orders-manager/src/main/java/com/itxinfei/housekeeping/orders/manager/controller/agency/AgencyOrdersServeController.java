package com.itxinfei.housekeeping.orders.manager.controller.agency;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import com.itxinfei.housekeeping.orders.manager.model.dto.request.*;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersServeDetailResDTO;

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



@RestController("orders-agency")

@Tag(name = "机构端-服务单相关接口")

@RequestMapping("/agency")

public class AgencyOrdersServeController {



    @Resource

    private IOrdersServeManagerService ordersServeManagerService;



    @GetMapping("/queryForPage")

    @Operation(summary = "服务单分页列表，提供给机构端")

    public PageResult<OrdersServeResDTO> queryForPage(OrdersServePageQueryReqDTO ordersServePageQueryReqDTO) {

        return ordersServeManagerService.queryForPage(UserContext.currentUserId(), UserContext.currentUser().getUserType(), ordersServePageQueryReqDTO);

    }



    @PostMapping("/allocation")

    @Operation(summary = "人员分配")

    public void allocation(@Validated @RequestBody OrdersServeAllocationReqDTO ordersServeAllocationReqDTO) {

        ordersServeManagerService.allocation(ordersServeAllocationReqDTO.getId(), UserContext.currentUserId(), ordersServeAllocationReqDTO.getInstitutionStaffId());

    }



    @DeleteMapping("/serve/{id}")

    @Operation(summary = "机构端删除服务")

    @Parameters({@Parameter(name = "id", description = "服务单id", required = true)})

    public void serveDelete(@PathVariable("id") Long id) {

        ordersServeManagerService.deleteServe(id, UserContext.currentUserId(), UserContext.currentUser().getUserType());

    }



    @PostMapping("/start")

    @Operation(summary = "机构端开始服务")

    public void serveStart(@Validated @RequestBody ServeStartReqDTO serveStartReqDTO) {

        ordersServeManagerService.serveStart(serveStartReqDTO, UserContext.currentUserId());

    }



    @PostMapping("/finish")

    @Operation(summary = "机构端完成服务")

    public void serveFinish(@Validated @RequestBody ServeFinishedReqDTO serveFinishedReqDTO) {

        ordersServeManagerService.serveFinished(serveFinishedReqDTO, UserContext.currentUserId(), UserContext.currentUser().getUserType());

    }



    @PostMapping("/cancel")

    @Operation(summary = "机构端取消服务")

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

    @Operation(summary = "用于机构端服务单状态数量,只统计待分配、待服务、待完成三种状态的订单")

    public OrdersServeStatusNumResDTO countServeStatusNum() {

        return ordersServeManagerService.countServeStatusNum(UserContext.currentUserId());

    }

}

