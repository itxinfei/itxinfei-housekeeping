package com.xinfei.api.publics;

import com.xinfei.api.publics.dto.response.OpenIdResDTO;
import com.xinfei.api.publics.dto.response.PhoneResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author itcast
 */
@FeignClient(contextId = "xinfei-publics", value = "xinfei-publics", path = "/publics/inner/wechat")
public interface WechatApi {

    @GetMapping("/getOpenId")
    OpenIdResDTO getOpenId(@RequestParam("code") String code);

    @GetMapping("/getPhone")
    PhoneResDTO getPhone(@RequestParam("code") String code);
}
