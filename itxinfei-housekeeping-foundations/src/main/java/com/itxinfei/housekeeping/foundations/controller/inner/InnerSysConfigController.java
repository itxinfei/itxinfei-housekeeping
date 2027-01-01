package com.itxinfei.housekeeping.foundations.controller.inner;

import com.itxinfei.housekeeping.foundations.model.dto.response.SysConfigResDTO;
import com.itxinfei.housekeeping.foundations.service.ISysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内部接口 - 参数中心读取（GAP-CFG-001，业务代码统一经此读配置，禁止直读 Nacos/@Value）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@RestController
@RequestMapping("/inner/sys-config")
@Tag(name = "内部接口 - 参数中心相关接口")
public class InnerSysConfigController {

    @Resource
    private ISysConfigService sysConfigService;

    @GetMapping("/get")
    @Operation(summary = "读取单个配置值（三级查找，未命中返回 null，调用方显式给默认值）")
    public String get(@RequestParam("key") String key,
                      @RequestParam(value = "cityCode", required = false) String cityCode) {
        return sysConfigService.getString(key, cityCode, null, null);
    }

    @GetMapping("/batch-get")
    @Operation(summary = "批量读取配置值（一次拉取多个 key，减少 Feign 往返）")
    public List<SysConfigResDTO> batchGet(@RequestParam("keys") List<String> keys,
                                          @RequestParam(value = "cityCode", required = false) String cityCode) {
        return sysConfigService.listByKeys(keys, cityCode);
    }
}
