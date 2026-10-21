package com.xinfei.orders.seize.controller.agency;

import com.xinfei.mvc.utils.UserContext;
import com.xinfei.orders.seize.model.dto.request.OrdersSeizeReqDTO;
import com.xinfei.orders.seize.model.dto.request.OrdersSerizeListReqDTO;
import com.xinfei.orders.seize.model.dto.response.OrdersSeizeListResDTO;
import com.xinfei.orders.seize.service.IOrdersSeizeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@Api(tags = "机构端 - 抢单相关接口")
@RequestMapping("/agency")
@Slf4j
public class AgencyOrdersSeizeController {

    @Resource
    private IOrdersSeizeService ordersSeizeService;


    @GetMapping("")
    @ApiOperation("机构端抢单列表")
    public OrdersSeizeListResDTO queryForList(OrdersSerizeListReqDTO ordersSerizeListReqDTO) {
        return ordersSeizeService.queryForList(ordersSerizeListReqDTO);
    }

    @PostMapping("")
    @ApiOperation("机构端抢单")
    public void seize(@RequestBody OrdersSeizeReqDTO ordersSeizeReqDTO) {
        ordersSeizeService.seize(ordersSeizeReqDTO.getId(), UserContext.currentUserId(), UserContext.currentUser().getUserType(), false);
    }
}
