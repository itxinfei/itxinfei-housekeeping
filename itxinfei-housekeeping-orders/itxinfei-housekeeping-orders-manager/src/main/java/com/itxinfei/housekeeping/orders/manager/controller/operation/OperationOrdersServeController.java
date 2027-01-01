package com.itxinfei.housekeeping.orders.manager.controller.operation;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersServePageQueryByServeProviderReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.ServeMonitorPageReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.*;

import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("orders-operation")

@Tag(name = "运营端-服务单相关接口")

@RequestMapping("/operation/ordersServe")

public class OperationOrdersServeController {



    @Resource

    private IOrdersServeManagerService ordersServeManagerService;



    @GetMapping("/pageQueryByServeProvider")

    @Operation(summary = "查询服务人员/机构服务数据")

    public PageResult<ServeProviderServeResDTO> pageQueryByServeProvider(OrdersServePageQueryByServeProviderReqDTO ordersServePageQueryByCurrentUserReqDTO) {

        return ordersServeManagerService.pageQueryByServeProvider(ordersServePageQueryByCurrentUserReqDTO);

    }

    @GetMapping("/monitor/page")
    @Operation(summary = "服务单监管聚合（OP-ORD-006，按服务者汇总接单/完成/取消/违约与时长）")
    public PageResult<ServeMonitorResDTO> monitorPage(ServeMonitorPageReqDTO req) {
        return ordersServeManagerService.pageServeMonitor(req);
    }

    @GetMapping("/newbieCheck")
    @Operation(summary = "新手单抽检清单（S4-B4，前 N 单 100% 抽检）")
    public PageResult<com.itxinfei.housekeeping.orders.manager.model.dto.response.NewbieCheckResDTO> pageNewbieCheck(
            @RequestParam(value = "pageNo", required = false) Long pageNo,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestParam(value = "serveProviderId", required = false) Long serveProviderId,
            @RequestParam(value = "serveStatus", required = false) Integer serveStatus) {
        return ordersServeManagerService.pageNewbieCheck(pageNo, pageSize, serveProviderId, serveStatus);
    }

}

