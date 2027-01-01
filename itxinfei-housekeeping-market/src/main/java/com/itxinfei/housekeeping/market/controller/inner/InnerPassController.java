package com.itxinfei.housekeeping.market.controller.inner;

import com.itxinfei.housekeeping.api.market.PassApi;
import com.itxinfei.housekeeping.api.market.dto.request.PassApplyReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassApplyResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassUserResDTO;
import com.itxinfei.housekeeping.market.service.IPassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内部接口 - 次卡核销/回退（供订单服务 Feign 调用，不对 C 端暴露）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/inner/pass")
@Tag(name = "内部接口 - 次卡相关接口")
public class InnerPassController implements PassApi {

    @Resource
    private IPassService passService;

    @Override
    @GetMapping("/list-by-user")
    @Operation(summary = "查询用户可用次卡")
    public List<PassUserResDTO> listByUser(Long userId) {
        return passService.listByUser(userId);
    }

    @Override
    @PostMapping("/apply")
    @Operation(summary = "下单核销次卡")
    public PassApplyResDTO apply(@RequestBody PassApplyReqDTO reqDTO) {
        return passService.apply(reqDTO);
    }

    @Override
    @PostMapping("/back-by-orders")
    @Operation(summary = "按订单回退次卡核销")
    public void backByOrdersId(Long ordersId) {
        passService.backByOrdersId(ordersId);
    }
}
