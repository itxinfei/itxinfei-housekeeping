package com.itxinfei.housekeeping.api.publics;

import com.itxinfei.housekeeping.api.publics.dto.response.OpenIdResDTO;
import com.itxinfei.housekeeping.api.publics.dto.response.PhoneResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-publics", value = "itxinfei-housekeeping-publics", path = "/publics/inner/wechat")
public interface WechatApi {

    @GetMapping("/getOpenId")
    OpenIdResDTO getOpenId(@RequestParam("code") String code);

    @GetMapping("/getPhone")
    PhoneResDTO getPhone(@RequestParam("code") String code);
}
