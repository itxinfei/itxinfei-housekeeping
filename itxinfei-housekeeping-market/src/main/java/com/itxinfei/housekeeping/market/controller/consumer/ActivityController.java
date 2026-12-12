package com.itxinfei.housekeeping.market.controller.consumer;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.market.model.dto.request.ActivityQueryForPageReqDTO;

import com.itxinfei.housekeeping.market.model.dto.request.ActivitySaveReqDTO;

import com.itxinfei.housekeeping.market.model.dto.response.ActivityInfoResDTO;

import com.itxinfei.housekeeping.market.model.dto.request.SeizeCouponReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.SeizeCouponInfoResDTO;

import com.itxinfei.housekeeping.market.service.IActivityService;

import com.itxinfei.housekeeping.market.service.ICouponService;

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
    public List<SeizeCouponInfoResDTO> list(@io.swagger.v3.oas.annotations.Parameter(name = "cityCode", description = "城市编码，可空；传入时按活动城市范围过滤")
                                            @org.springframework.web.bind.annotation.RequestParam(value = "cityCode", required = false) String cityCode) {
        return activityService.queryAvailableList(cityCode);
    }

    @Operation(summary = "领取活动券")
    @PostMapping("/seize")
    public void seize(@Validated @RequestBody SeizeCouponReqDTO reqDTO) {
        couponService.seizeCoupon(reqDTO.getId(), reqDTO.getCityCode());
    }


}

