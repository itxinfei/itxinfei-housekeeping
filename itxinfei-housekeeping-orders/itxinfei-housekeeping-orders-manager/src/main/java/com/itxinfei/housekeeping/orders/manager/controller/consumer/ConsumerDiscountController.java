package com.itxinfei.housekeeping.orders.manager.controller.consumer;

import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.service.IDiscountTierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端-阶梯折扣（S3-A2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@RestController("consumerDiscountController")
@Validated
@Tag(name = "用户端-阶梯折扣")
@RequestMapping("/consumer/discount")
public class ConsumerDiscountController {

    @Resource
    private IDiscountTierService discountTierService;

    @GetMapping("/my")
    @Operation(summary = "我的阶梯折扣（含还差几单升档）")
    public DiscountMyResDTO my() {
        return discountTierService.myDiscount(UserContext.currentUserId());
    }
}
