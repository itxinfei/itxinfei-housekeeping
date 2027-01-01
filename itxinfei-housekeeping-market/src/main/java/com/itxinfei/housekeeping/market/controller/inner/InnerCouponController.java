package com.itxinfei.housekeeping.market.controller.inner;

import com.itxinfei.housekeeping.api.market.CouponApi;
import com.itxinfei.housekeeping.api.market.dto.request.CompensationCouponReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CompensationCouponResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponShareSnapshotDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponUseResDTO;
import com.itxinfei.housekeeping.market.service.ICouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 内部接口 - 优惠券核销/回退（供订单服务 Feign 调用，不对 C 端暴露）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-23
 */
@RestController
@RequestMapping("/inner/coupon")
@Tag(name = "内部接口 - 优惠券相关接口")
public class InnerCouponController implements CouponApi {

    @Resource
    private ICouponService couponService;

    @Override
    @Operation(summary = "查询当前用户可用优惠券")
    public List<AvailableCouponsResDTO> getAvailable(@org.springframework.web.bind.annotation.RequestParam("totalAmount") BigDecimal totalAmount,
                                                    @org.springframework.web.bind.annotation.RequestParam(value = "cityCode", required = false) String cityCode,
                                                    @org.springframework.web.bind.annotation.RequestParam(value = "serveItemId", required = false) Long serveItemId) {
        return couponService.getAvailable(totalAmount, cityCode, serveItemId);
    }

    @Override
    @Operation(summary = "核销优惠券")
    public CouponUseResDTO use(CouponUseReqDTO couponUseReqDTO) {
        return couponService.use(couponUseReqDTO);
    }

    @PostMapping("/use-back")
    @Operation(summary = "优惠券使用回退（订单取消/退款时调用）")
    public void useBack(@RequestBody CouponUseBackReqDTO reqDTO) {
        couponService.useBack(reqDTO);
    }

    @Override
    @PostMapping("/use-back/by-order")
    @Operation(summary = "按订单号回退该单已核销优惠券")
    public void useBackByOrdersId(@org.springframework.web.bind.annotation.RequestParam("ordersId") Long ordersId) {
        couponService.useBackByOrdersId(ordersId);
    }

    @Override
    @GetMapping("/count-unused")
    @Operation(summary = "统计用户未使用优惠券数量")
    public Integer countUnusedByUserId(@org.springframework.web.bind.annotation.RequestParam("userId") Long userId) {
        return couponService.countUnusedByUserId(userId);
    }

    @Override
    @Operation(summary = "承诺补偿定向赠券（内部接口）")
    public CompensationCouponResDTO grantCompensationCoupon(@RequestBody CompensationCouponReqDTO reqDTO) {
        return couponService.grantCompensationCoupon(reqDTO);
    }

    @Override
    @GetMapping("/by-order")
    @Operation(summary = "按订单号查已核销券分摊信息（内部接口）")
    public CouponShareSnapshotDTO getByOrdersId(@org.springframework.web.bind.annotation.RequestParam("ordersId") Long ordersId) {
        return couponService.getShareSnapshotByOrdersId(ordersId);
    }

    @Override
    @GetMapping("/{id}")
    @Operation(summary = "按券id查券分摊信息（内部接口）")
    public CouponShareSnapshotDTO getById(@org.springframework.web.bind.annotation.PathVariable("id") Long id) {
        return couponService.getShareSnapshotById(id);
    }
}
