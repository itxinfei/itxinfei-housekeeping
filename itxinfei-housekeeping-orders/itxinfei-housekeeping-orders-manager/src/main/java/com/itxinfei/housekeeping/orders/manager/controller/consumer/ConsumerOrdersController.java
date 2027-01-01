package com.itxinfei.housekeeping.orders.manager.controller.consumer;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;

import com.itxinfei.housekeeping.api.orders.dto.request.OrderCancelReqDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;

import com.itxinfei.housekeeping.common.model.CurrentUserInfo;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersPayReqDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.request.PlaceOrderReqDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersPayResDTO;

import com.itxinfei.housekeeping.orders.manager.model.dto.response.PlaceOrderResDTO;

import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;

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

@RestController("consumerOrdersController")

@Tag(name = "用户端-订单相关接口")

@RequestMapping("/consumer/orders")

public class ConsumerOrdersController {

    @Resource

    private IOrdersCreateService ordersCreateService;

    @Resource

    private IOrdersManagerService ordersManagerService;



    @GetMapping("/getAvailableCoupons")

    @Operation(summary = "获取可用优惠券")

    @Parameters({@Parameter(name = "serveId", description = "服务id", required = true), @Parameter(name = "purNum", description = "购买数量，默认1")})

    public List<AvailableCouponsResDTO> getCoupons(@RequestParam(value = "serveId", required = true) Long serveId,

                                                   @RequestParam(value = "purNum", required = false, defaultValue = "1") Integer purNum) {

        return ordersCreateService.getAvailableCoupons(serveId, purNum);

    }



    @Operation(summary = "下单接口")

    @PostMapping("/place")

    public PlaceOrderResDTO place(@RequestBody PlaceOrderReqDTO placeOrderReqDTO) {

        // C 端不允许指定客户 id，防止替他人下单
        placeOrderReqDTO.setConsumerUserId(null);

        return ordersCreateService.placeOrder(placeOrderReqDTO);

    }



    @GetMapping("/consumerQueryList")

    @Operation(summary = "订单滚动分页查询")

    @Parameters({@Parameter(name = "ordersStatus", description = "订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消，700：已关闭"), @Parameter(name = "sortBy", description = "排序字段")})

    public List<OrderSimpleResDTO> consumerQueryList(@RequestParam(value = "ordersStatus", required = false) Integer ordersStatus,

                                                     @RequestParam(value = "sortBy", required = false) Long sortBy) {

        return ordersManagerService.consumerQueryList(UserContext.currentUserId(), ordersStatus, sortBy);

    }



    @GetMapping("/{id}")

    @Operation(summary = "根据订单id查询")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public OrderResDTO detail(@PathVariable("id") Long id) {

        return ordersManagerService.getDetail(id);

    }



    @PutMapping("/pay/{id}")

    @Operation(summary = "订单支付")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public OrdersPayResDTO pay(@PathVariable("id") Long id, @RequestBody OrdersPayReqDTO ordersPayReqDTO) {

        // C 端是小程序内支付，显式声明 JSAPI 场景；后台运营代客支付不带此标记，走 Native 二维码
        ordersPayReqDTO.setPayScene("JSAPI");
        return ordersCreateService.pay(id, ordersPayReqDTO);

    }



    @GetMapping("/pay/{id}/result")

    @Operation(summary = "查询订单支付结果")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public OrdersPayResDTO payResult(@PathVariable("id") Long id) {

        //支付结果

        int payStatus = ordersCreateService.getPayResultFromTradServer(id);

        OrdersPayResDTO ordersPayResDTO = new OrdersPayResDTO();

        ordersPayResDTO.setPayStatus(payStatus);

        return ordersPayResDTO;

    }



    //查询支付结果接口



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



    @PutMapping("/hide/{id}")

    @Operation(summary = "订单删除（隐藏）")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public void hide(@PathVariable("id") Long id) {

        CurrentUserInfo currentUserInfo = UserContext.currentUser();

        ordersManagerService.hide(id, currentUserInfo.getUserType(), currentUserInfo.getId());

    }

}

