package com.xinfei.market.controller.operation;





import com.xinfei.common.model.PageResult;

import com.xinfei.market.model.dto.request.CouponOperationPageQueryReqDTO;

import com.xinfei.market.model.dto.response.CouponInfoResDTO;

import com.xinfei.market.service.ICouponService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



@RestController("operationCouponController")

@RequestMapping("/operation/coupon")

@Tag(name = "运营端-优惠券相关接口")

public class CouponController {



    @Resource

    private ICouponService couponService;



    @GetMapping("/page")

    @Operation(summary = "根据活动id查询")

    public PageResult<CouponInfoResDTO> queryForPage(CouponOperationPageQueryReqDTO couponOperationPageQueryReqDTO) {

        return couponService.queryForPageOfOperation(couponOperationPageQueryReqDTO);

    }

}

