package com.itxinfei.housekeeping.orders.manager.controller.inner;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.orders.OrdersApi;
import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;

import com.itxinfei.housekeeping.orders.base.model.domain.Orders;

import com.itxinfei.housekeeping.orders.manager.service.IDiscountTierService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController

@Tag(name = "内部接口 - 订单相关接口")

@RequestMapping("/inner/orders")

public class InnerOrdersController implements OrdersApi {



    @Resource

    private IOrdersManagerService ordersManagerService;

    @Resource

    private IDiscountTierService discountTierService;





    @Override

    @GetMapping("/{id}")

    @Operation(summary = "根据订单id查询")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public OrderResDTO queryById(@PathVariable("id") Long id) {

        Orders orders = ordersManagerService.queryById(id);

        return BeanUtil.toBean(orders, OrderResDTO.class);

    }



    @Override

    @GetMapping("queryByIds")

    @Operation(summary = "根据订单id列表批量查询")

    @Parameters({@Parameter(name = "ids", description = "订单id列表", required = true)})

    public List<OrderResDTO> queryByIds(@RequestParam("ids") List<Long> ids) {

        List<Orders> ordersList = ordersManagerService.batchQuery(ids);

        return BeanUtil.copyToList(ordersList, OrderResDTO.class);

    }



    @Override

    @PutMapping("evaluate/{id}")

    @Operation(summary = "根据订单id评价")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public void evaluate(@PathVariable("id") Long id) {

        ordersManagerService.evaluationOrder(id);

    }

    @Override
    @GetMapping("/countInProgressByUserId")

    @Operation(summary = "统计用户进行中订单数量")

    @Parameters({@Parameter(name = "userId", description = "用户id", required = true)})

    public Integer countInProgressByUserId(@RequestParam("userId") Long userId) {

        return ordersManagerService.countInProgressByUserId(userId);

    }

    @Override
    @GetMapping("/discount/my")
    @Operation(summary = "查询我的阶梯折扣（S3-A2）")
    @Parameters({@Parameter(name = "userId", description = "用户id", required = true)})
    public DiscountMyResDTO getMyDiscount(@RequestParam("userId") Long userId) {
        return discountTierService.myDiscount(userId);
    }

    @Override
    @GetMapping("/coupon-share/batch")
    @Operation(summary = "批量查询订单券分摊快照（结算读取）")
    @Parameters({@Parameter(name = "ids", description = "订单id列表", required = true)})
    public List<OrderCouponShareResDTO> queryCouponShareByIds(@RequestParam("ids") List<Long> ids) {
        return ordersManagerService.queryCouponShare(ids);
    }

    @Override
    @GetMapping("/coupon-share/{id}")
    @Operation(summary = "查询单个订单券分摊快照")
    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})
    public OrderCouponShareResDTO queryCouponShareById(@PathVariable("id") Long id) {
        return ordersManagerService.queryCouponShare(java.util.Collections.singletonList(id)).stream()
                .findFirst().orElse(null);
    }

}

