package com.itxinfei.housekeeping.market.controller.consumer;

import com.itxinfei.housekeeping.api.market.dto.response.PassUserResDTO;
import com.itxinfei.housekeeping.market.service.IPassService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 消费者端 - 我的次卡（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/consumer/pass")
@Tag(name = "消费者端 - 次卡相关接口")
public class ConsumerPassController {

    @Resource
    private IPassService passService;

    @GetMapping("/list")
    @Operation(summary = "我的可用次卡")
    public List<PassUserResDTO> list() {
        return passService.listByUser(UserContext.currentUserId());
    }
}
