package com.xinfei.market.controller.consumer;



import com.xinfei.common.model.PageResult;

import com.xinfei.market.model.dto.request.ActivityQueryForPageReqDTO;

import com.xinfei.market.model.dto.request.ActivitySaveReqDTO;

import com.xinfei.market.model.dto.response.ActivityInfoResDTO;

import com.xinfei.market.model.dto.request.SeizeCouponReqDTO;
import com.xinfei.market.model.dto.response.SeizeCouponInfoResDTO;

import com.xinfei.market.service.IActivityService;

import com.xinfei.market.service.ICouponService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



@RestController("consumerActivityController")

@RequestMapping("/consumer/activity")

@Tag(name = "用户端-活动相关接口")

public class ActivityController {



    @Resource

    private IActivityService activityService;

    @Resource

    private ICouponService couponService;


    @Operation(summary = "可领活动列表")
    @GetMapping("/list")
    public List<SeizeCouponInfoResDTO> list() {
        return activityService.queryAvailableList();
    }

    @Operation(summary = "领取活动券")
    @PostMapping("/seize")
    public void seize(@Validated @RequestBody SeizeCouponReqDTO reqDTO) {
        couponService.seizeCoupon(reqDTO.getId());
    }


}

