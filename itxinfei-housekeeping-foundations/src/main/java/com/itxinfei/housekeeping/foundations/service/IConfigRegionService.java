package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO;
import com.itxinfei.housekeeping.foundations.model.domain.ConfigRegion;
import com.itxinfei.housekeeping.foundations.model.dto.request.ConfigRegionSetReqDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.ConfigRegionResDTO;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;

/**
 * <p>
 * 区域业务配置 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-21
 */
public interface IConfigRegionService extends IService<ConfigRegion> {

    /**
     * 获取区域配置
     *
     * @param id 区域id
     * @return 区域配置信息
     */
    ConfigRegionResDTO queryById(Long id);

    /**
     * 设置区域业务配置
     *
     * @param id 区域id
     * @param configRegionSetReqDTO 区域配置
     */
    void setConfigRegionById(Long id, ConfigRegionSetReqDTO configRegionSetReqDTO);

    /**
     * 初始化区域配置
     * @param id
     * @param cityCode
     */
    void init(Long id, String cityCode);

    /**
     * 查询所有的区域配置
     *
     * @return
     */
    List<ConfigRegionInnerResDTO> queryAll();

    /**
     * 根据城市编码获取区域配置
     *
     * @param cityCode 城市编码
     * @return 区域配置
     */
    ConfigRegionInnerResDTO queryByCityCode(String cityCode);
}
