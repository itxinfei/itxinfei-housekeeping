package com.itxinfei.housekeeping.api.market;

import com.itxinfei.housekeeping.api.market.dto.request.CompensationCouponReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CompensationCouponResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponShareSnapshotDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponUseResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(contextId = "itxinfei-housekeeping-market", value = "itxinfei-housekeeping-market", path = "/market/inner/coupon")
public interface CouponApi {

    @GetMapping("/available")
    List<AvailableCouponsResDTO> getAvailable(@org.springframework.web.bind.annotation.RequestParam("totalAmount") BigDecimal totalAmount,
                                              @org.springframework.web.bind.annotation.RequestParam(value = "cityCode", required = false) String cityCode,
                                              @org.springframework.web.bind.annotation.RequestParam(value = "serveItemId", required = false) Long serveItemId);

    @GetMapping("/use")
    CouponUseResDTO use(CouponUseReqDTO couponUseReqDTO);

    /**
     * 优惠券使用回退：订单取消/退款时把已核销券退回为未使用
     *
     * @param reqDTO 券id、订单id、用户id
     */
    @PostMapping("/use-back")
    void useBack(@RequestBody CouponUseBackReqDTO reqDTO);

    /**
     * 按订单号回退该单已核销的优惠券（订单取消/退款时调用，内部接口）
     *
     * @param ordersId 订单号
     */
    @PostMapping("/use-back/by-order")
    void useBackByOrdersId(@org.springframework.web.bind.annotation.RequestParam("ordersId") Long ordersId);

    /**
     * 统计用户未使用优惠券数量（账号注销前置校验，内部接口）
     *
     * @param userId 用户id
     * @return 未使用券数量
     */
    @GetMapping("/count-unused")
    Integer countUnusedByUserId(@org.springframework.web.bind.annotation.RequestParam("userId") Long userId);

    /**
     * 承诺补偿定向赠券：为指定用户落一张无门槛直减补偿券（PRM-001，内部接口）
     *
     * @param reqDTO 受赠用户、面额、活动id、有效期天数、来源订单
     * @return 落库券信息（券id、面额、有效期）
     */
    @PostMapping("/grant-compensation")
    CompensationCouponResDTO grantCompensationCoupon(@RequestBody CompensationCouponReqDTO reqDTO);

    /**
     * 按订单号查已核销券信息（支付成功/结算读取快照用，内部接口）
     *
     * @param ordersId 订单号
     * @return 券分摊快照；未查到返回 null
     */
    @GetMapping("/by-order")
    CouponShareSnapshotDTO getByOrdersId(@org.springframework.web.bind.annotation.RequestParam("ordersId") Long ordersId);

    /**
     * 按券id查发行方与实抵额（对账/补算用，内部接口）
     *
     * @param id 优惠券id
     * @return 券分摊快照；未查到返回 null
     */
    @GetMapping("/{id}")
    CouponShareSnapshotDTO getById(@org.springframework.web.bind.annotation.PathVariable("id") Long id);
}
