package com.itxinfei.housekeeping.trade.controller.inner;

import com.itxinfei.housekeeping.api.trade.InsuranceApi;
import com.itxinfei.housekeeping.api.trade.dto.response.InsuranceResDTO;
import com.itxinfei.housekeeping.trade.model.domain.OrderInsurance;
import com.itxinfei.housekeeping.trade.service.IOrderInsuranceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口-订单保障（需求文档 26 §3.4）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("innerInsuranceController")
@RequestMapping("/inner/insurance")
@Tag(name = "内部接口 - 订单保障")
public class InnerInsuranceController implements InsuranceApi {

    @Resource
    private IOrderInsuranceService orderInsuranceService;

    @Override
    @GetMapping("/{ordersId}")
    @Operation(summary = "查订单保障，无记录返回空")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public InsuranceResDTO get(@PathVariable("ordersId") Long ordersId) {
        OrderInsurance insurance = orderInsuranceService.get(ordersId);
        return insurance == null ? null : orderInsuranceService.toResDTO(insurance);
    }

    @Override
    @PostMapping("/issue")
    @Operation(summary = "出单（幂等，运营补偿用）")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public InsuranceResDTO issue(@RequestParam("ordersId") Long ordersId) {
        OrderInsurance insurance = orderInsuranceService.issue(ordersId);
        return insurance == null ? null : orderInsuranceService.toResDTO(insurance);
    }

    @Override
    @PostMapping("/cancel")
    @Operation(summary = "退保")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public InsuranceResDTO cancel(@RequestParam("ordersId") Long ordersId) {
        OrderInsurance insurance = orderInsuranceService.cancel(ordersId);
        return insurance == null ? null : orderInsuranceService.toResDTO(insurance);
    }

    @Override
    @PostMapping("/claim")
    @Operation(summary = "理赔（工单结案走保险时调用）")
    @Parameters({@Parameter(name = "ordersId", description = "订单id", required = true)})
    public InsuranceResDTO claim(@RequestParam("ordersId") Long ordersId) {
        return orderInsuranceService.toResDTO(orderInsuranceService.claim(ordersId));
    }
}
