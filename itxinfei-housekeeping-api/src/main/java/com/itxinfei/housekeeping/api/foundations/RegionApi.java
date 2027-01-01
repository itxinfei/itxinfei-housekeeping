package com.itxinfei.housekeeping.api.foundations;

import com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 内部接口 - 区域相关接口
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-foundations", value = "itxinfei-housekeeping-foundations", path = "/foundations/inner/region")
public interface RegionApi {

    /**
     * 获取所有区域的业务调度配置
     *
     * @return 业务调度配置
     */
    @GetMapping("/findAllConfigRegion")
    List<ConfigRegionInnerResDTO> findAll();

    /**
     * 根据区域id获取区域调度配置
     *
     * @param id 区域id
     * @return 区域调度配置
     */
    @GetMapping("/findConfigRegionById/{id}")
    ConfigRegionInnerResDTO findConfigRegionById(@PathVariable("id") Long id);

    /**
     * 根据城市编码获取区域配置
     *
     * @param cityCode 城市编码
     * @return
     */
    @GetMapping("/findConfigRegionByCityCode")
    ConfigRegionInnerResDTO findConfigRegionByCityCode(@RequestParam("cityCode") String cityCode);

    /**
     * 已开通服务的城市编码列表（CU-ADR-002：地址新增/编辑时校验城市是否开通）
     *
     * @return 已开通城市编码集合
     */
    @GetMapping("/activeCityCodes")
    List<String> activeCityCodes();


}
