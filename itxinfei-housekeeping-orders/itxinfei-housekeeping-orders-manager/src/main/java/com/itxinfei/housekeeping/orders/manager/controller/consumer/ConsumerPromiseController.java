package com.itxinfei.housekeeping.orders.manager.controller.consumer;

import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IPromiseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端-服务承诺（需求文档 26 §4）：目前仅开放不满意重做申请，超时必赔由系统判定
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("consumerPromiseController")
@Validated
@Tag(name = "用户端-服务承诺")
@RequestMapping("/consumer/promise")
public class ConsumerPromiseController {

    @Resource
    private IPromiseService promiseService;

    @PostMapping("/redo/{ordersId}")
    @Operation(summary = "申请不满意重做，生成质量投诉工单由运营受理后排单")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public AfterSaleTicketSimpleResDTO applyRedo(@PathVariable("ordersId") Long ordersId) {
        return promiseService.applyRedo(ordersId, UserContext.currentUserId());
    }
}
