package com.xinfei.orders.manager.controller.operation;



import cn.hutool.core.bean.BeanUtil;

import com.xinfei.api.orders.dto.request.OrderCancelReqDTO;

import com.xinfei.api.orders.dto.response.OrderSimpleResDTO;

import com.xinfei.common.model.CurrentUserInfo;

import com.xinfei.common.model.PageResult;

import com.xinfei.mvc.utils.UserContext;

import com.xinfei.orders.manager.model.dto.request.OrderPageQueryReqDTO;

import com.xinfei.orders.manager.model.dto.request.OrderAssignReqDTO;

import com.xinfei.orders.manager.model.dto.request.ExceptionOrderPageReqDTO;

import com.xinfei.orders.manager.model.dto.OrderCancelDTO;

import com.xinfei.orders.manager.model.dto.response.ExceptionOrderResDTO;

import com.xinfei.orders.manager.model.dto.response.OperationDashboardSummaryResDTO;
import com.xinfei.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.xinfei.orders.manager.model.dto.response.OperationOverTimeCountResDTO;

import com.xinfei.orders.manager.service.IOrdersManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei

 */

@RestController("operationOrdersController")

@Tag(name = "运营端-订单相关接口")

@RequestMapping("/operation/orders")

public class OperationOrdersController {

    @Resource

    private IOrdersManagerService ordersManagerService;



    @GetMapping("/page")

    @Operation(summary = "订单分页查询")

    public PageResult<OrderSimpleResDTO> page(OrderPageQueryReqDTO orderPageQueryReqDTO) {

        return ordersManagerService.operationPageQuery(orderPageQueryReqDTO);

    }



    @GetMapping("/aggregation/{id}")

    @Operation(summary = "订单详情")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public OperationOrdersDetailResDTO aggregation(@PathVariable("id") Long id) {

        return ordersManagerService.aggregation(id);

    }



    @PutMapping("/cancel")

    @Operation(summary = "取消订单")

    public void cancel(@RequestBody OrderCancelReqDTO orderCancelReqDTO) {

        OrderCancelDTO orderCancelDTO = BeanUtil.toBean(orderCancelReqDTO, OrderCancelDTO.class);

        CurrentUserInfo currentUserInfo = UserContext.currentUser();

        orderCancelDTO.setCurrentUserId(currentUserInfo.getId());

        orderCancelDTO.setCurrentUserName(currentUserInfo.getName());

        orderCancelDTO.setCurrentUserType(currentUserInfo.getUserType());

        ordersManagerService.cancel(orderCancelDTO);

    }


    @GetMapping("/exception/page")

    @Operation(summary = "异常订单池分页（转人工订单）")

    public PageResult<ExceptionOrderResDTO> exceptionPage(ExceptionOrderPageReqDTO reqDTO) {

        return ordersManagerService.exceptionPage(reqDTO);

    }


    @PutMapping("/redispatch/{id}")

    @Operation(summary = "异常池重新派单")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public void redispatch(@PathVariable("id") Long id) {

        ordersManagerService.redispatch(id);

    }


    @PutMapping("/assign")

    @Operation(summary = "人工指派服务者/机构")

    public void assign(@RequestBody OrderAssignReqDTO reqDTO) {

        ordersManagerService.assign(reqDTO);

    }


    @GetMapping("/over-time-count")

    @Operation(summary = "运营看板超时订单计数（派单超时 + 服务超时，仅提醒）")

    public OperationOverTimeCountResDTO overTimeCount() {

        return ordersManagerService.countOverTime();

    }


    @GetMapping("/dashboard-summary")

    @Operation(summary = "运营看板首页汇总（OP-DASH-001 全量指标）")

    public OperationDashboardSummaryResDTO dashboardSummary() {

        return ordersManagerService.dashboardSummary();

    }

}

