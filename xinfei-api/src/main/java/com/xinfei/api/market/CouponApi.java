package com.xinfei.api.market;

import com.xinfei.api.market.dto.request.CouponUseReqDTO;
import com.xinfei.api.market.dto.response.AvailableCouponsResDTO;
import com.xinfei.api.market.dto.response.CouponUseResDTO;
import com.xinfei.utils.MyQueryMapEncoder;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(contextId = "xinfei-market", value = "xinfei-market", path = "/market/coupon")
public interface CouponApi {

    @GetMapping("/available")
    List<AvailableCouponsResDTO> getAvailable(BigDecimal totalAmount);

    @GetMapping("/use")
    CouponUseResDTO use(CouponUseReqDTO couponUseReqDTO);
}
