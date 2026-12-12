package com.itxinfei.housekeeping.market.controller.operation;


import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.market.model.dto.request.CouponOperationPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.CouponUseBackPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.CouponVoidReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponUseBackResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponVoidResultResDTO;
import com.itxinfei.housekeeping.market.service.ICouponService;
import com.itxinfei.housekeeping.market.service.ICouponUseBackService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import jakarta.annotation.Resource;


@RestController("operationCouponController")

@RequestMapping("/operation/coupon")

@Tag(name = "运营端-优惠券相关接口")
public class CouponController {


    @Resource

    private ICouponService couponService;

    @Resource
    private ICouponUseBackService couponUseBackService;


    @GetMapping("/page")

    @Operation(summary = "根据活动id查询")

    public PageResult<CouponInfoResDTO> queryForPage(CouponOperationPageQueryReqDTO couponOperationPageQueryReqDTO) {

        return couponService.queryForPageOfOperation(couponOperationPageQueryReqDTO);

    }

    @GetMapping("/use-back/page")
    @Operation(summary = "券回退流水分页查询（OP-CPN-002）")
    public PageResult<CouponUseBackResDTO> useBackPage(CouponUseBackPageQueryReqDTO req) {
        return couponUseBackService.pageQuery(req);
    }

    @PostMapping("/void")
    @Operation(summary = "手动作废优惠券（OP-CPN-003）")
    public CouponVoidResultResDTO voidCoupons(@RequestBody CouponVoidReqDTO req) {
        return couponService.voidCoupons(req);
    }

}
