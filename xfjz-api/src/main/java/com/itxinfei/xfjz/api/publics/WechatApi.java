package com.itxinfei.xfjz.api.publics;

import com.itxinfei.xfjz.api.publics.dto.response.OpenIdResDTO;
import com.itxinfei.xfjz.api.publics.dto.response.PhoneResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author itxinfei
 */
@FeignClient(contextId = "xfjz-publics", value = "xfjz-publics", path = "/publics/inner/wechat")
public interface WechatApi {

    @GetMapping("/getOpenId")
    OpenIdResDTO getOpenId(@RequestParam("code") String code);

    @GetMapping("/getPhone")
    PhoneResDTO getPhone(@RequestParam("code") String code);
}
