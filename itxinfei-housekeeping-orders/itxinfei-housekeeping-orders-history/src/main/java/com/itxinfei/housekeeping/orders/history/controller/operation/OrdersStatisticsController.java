package com.itxinfei.housekeeping.orders.history.controller.operation;



import com.itxinfei.housekeeping.orders.history.model.dto.request.OrderStatisticsGroupReqDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.OrderStatisticsGroupResDTO;

import com.itxinfei.housekeeping.orders.history.model.dto.response.OperationHomePageResDTO;

import com.itxinfei.housekeeping.orders.history.service.OrdersStatisticsService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import java.time.LocalDateTime;

import java.util.List;



/**

 * 订单统计

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/21 15:15

 **/

@Tag(name = "运营端 - 订单统计相关接口")

@RestController("operationOrdersStatisticsController")

@RequestMapping("/operation/orders-statistics")

public class OrdersStatisticsController {

    @Resource

    private OrdersStatisticsService ordersStatisticsService;



    @GetMapping("/homePage")

    @Operation(summary = "运营端首页数据")

    @Parameters({@Parameter(name = "minTime", description = "开始时间", required = true), @Parameter(name = "maxTime", description = "结束时间", required = true)})

    public OperationHomePageResDTO homePage(@RequestParam("minTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime minTime,

                                            @RequestParam("maxTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime maxTime) {

        return ordersStatisticsService.homePage(minTime, maxTime);

    }



    @GetMapping("/group")

    @Operation(summary = "订单多维统计分组（OP-DASH-002）")

    public List<OrderStatisticsGroupResDTO> groupStatistics(OrderStatisticsGroupReqDTO req) {

        return ordersStatisticsService.groupStatistics(req);

    }


    @GetMapping("/group/export")

    @Operation(summary = "分组统计报表导出（OP-DASH-003，与页面同口径）")

    public void exportGroupStatistics(OrderStatisticsGroupReqDTO req, HttpServletResponse response) throws IOException {

        ordersStatisticsService.exportGroupStatistics(req, response);

    }



    /**

     * 文件下载并且失败的时候返回json（默认失败了会返回一个有部分数据的Excel）

     *

     * @since 2.1.1

     */

    @GetMapping("downloadStatistics")

    @Operation(summary = "导出统计数据")

    @Parameters({@Parameter(name = "minTime", description = "开始时间", required = true), @Parameter(name = "maxTime", description = "结束时间", required = true)})

    public void downloadStatistics(@RequestParam("minTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime minTime,

                                   @RequestParam("maxTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime maxTime) throws IOException {

        ordersStatisticsService.downloadStatistics(minTime, maxTime);

    }

}

