package com.itxinfei.housekeeping.orders.manager.controller.consumer;

import com.itxinfei.housekeeping.api.trade.InsuranceApi;
import com.itxinfei.housekeeping.api.trade.dto.response.InsuranceResDTO;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端-订单保障（需求文档 26 §3.4）
 * <p>保障数据在 trade 域，客户侧入口挂在订单侧，避免新增跨域路由。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("consumerInsuranceController")
@Validated
@Tag(name = "用户端-订单保障")
@RequestMapping("/consumer/orders")
public class ConsumerInsuranceController {

    @Resource
    private InsuranceApi insuranceApi;

    @Resource
    private IOrdersManagerService ordersManagerService;

    @GetMapping("/{ordersId}/insurance")
    @Operation(summary = "查订单保障；未出单返回“保障准备中”，不报错")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public InsuranceResDTO get(@PathVariable("ordersId") Long ordersId) {
        Orders orders = ordersManagerService.queryById(ordersId);
        if (orders == null) {
            throw new ForbiddenOperationException("订单不存在");
        }
        if (!UserContext.currentUserId().equals(orders.getUserId())) {
            throw new ForbiddenOperationException("非本人订单不可查看保障");
        }
        InsuranceResDTO resDTO = insuranceApi.get(ordersId);
        if (resDTO != null) {
            return resDTO;
        }
        // 无记录：可能是开关未开或支付回调未完成，用"保障准备中"占位，不给客户 500
        return new InsuranceResDTO()
                .setOrdersId(ordersId)
                .setStatusDesc("保障准备中");
    }
}
