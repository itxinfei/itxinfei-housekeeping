package com.itxinfei.housekeeping.api.foundations;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeTypeSimpleResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 内部接口 - 服务类型相关接口
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-foundations", value = "itxinfei-housekeeping-foundations", path = "/foundations/inner/serve-type")
public interface ServeTypeApi {

    @GetMapping("/listByIds")
    List<ServeTypeSimpleResDTO> listByIds(@RequestParam("ids") List<Long> ids);
}
