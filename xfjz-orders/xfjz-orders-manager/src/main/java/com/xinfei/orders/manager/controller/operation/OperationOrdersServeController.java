package com.xinfei.orders.manager.controller.operation;



import com.xinfei.common.model.PageResult;

import com.xinfei.orders.manager.model.dto.request.OrdersServePageQueryByServeProviderReqDTO;

import com.xinfei.orders.manager.model.dto.response.*;

import com.xinfei.orders.manager.service.IOrdersServeManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei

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

}

