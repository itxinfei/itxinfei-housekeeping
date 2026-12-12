package com.itxinfei.housekeeping.market.controller.consumer;



import com.itxinfei.housekeeping.common.expcetions.BadRequestException;

import com.itxinfei.housekeeping.market.model.dto.request.SeizeCouponReqDTO;

import com.itxinfei.housekeeping.market.model.dto.response.CouponInfoResDTO;

import com.itxinfei.housekeeping.market.service.ICouponService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



@RestController("consumerCouponController")

@RequestMapping("/consumer/coupon")

@Tag(name = "用户端-优惠券相关接口")

public class CouponController {



    @Resource

    private ICouponService couponService;



    @GetMapping("/my")

    @Operation(summary = "我的优惠券列表")

    @Parameters({@Parameter(name = "lastId", description = "上一次查询最后一张优惠券id"), @Parameter(name = "status", description = "优惠券状态，1:未使用，2:已使用，3:已过期，4:已作废", required = true)})

    public List<CouponInfoResDTO> queryMyCouponForPage(@RequestParam(value = "lastId", required = false) Long lastId,

                                                       @RequestParam(value = "status", required = true) Integer status) {

        return couponService.queryForList(lastId, UserContext.currentUserId(), status);

    }



}

