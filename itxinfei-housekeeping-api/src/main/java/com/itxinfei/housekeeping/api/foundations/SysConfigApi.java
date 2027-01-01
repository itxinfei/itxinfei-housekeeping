package com.itxinfei.housekeeping.api.foundations;

import com.itxinfei.housekeeping.api.foundations.dto.response.SysConfigInnerResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 内部接口 - 参数中心（GAP-CFG-001，业务代码统一经此读配置的唯一入口）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@FeignClient(contextId = "itxinfei-housekeeping-foundations-config", value = "itxinfei-housekeeping-foundations", path = "/foundations/inner/sys-config")
public interface SysConfigApi {

    /**
     * 读取单个配置值（三级查找：对象级 → 城市级 → 平台级）
     *
     * @param key      配置键，如 order.pay.timeoutMinutes
     * @param cityCode 城市码，可为空
     * @return 配置值，未命中返回 null（调用方显式给默认值）
     */
    @GetMapping("/get")
    String get(@RequestParam("key") String key, @RequestParam(value = "cityCode", required = false) String cityCode);

    /**
     * 批量读取配置值
     *
     * @param keys     配置键列表
     * @param cityCode 城市码，可为空
     * @return 配置值列表
     */
    @GetMapping("/batch-get")
    List<SysConfigInnerResDTO> batchGet(@RequestParam("keys") List<String> keys,
                                        @RequestParam(value = "cityCode", required = false) String cityCode);
}
