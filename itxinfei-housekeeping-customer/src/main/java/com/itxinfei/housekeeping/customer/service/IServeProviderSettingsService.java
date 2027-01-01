package com.itxinfei.housekeeping.customer.service;

import com.itxinfei.housekeeping.customer.model.domain.ServeProviderSettings;
import com.itxinfei.housekeeping.customer.model.dto.request.ServePickUpReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.ServeScopeSetReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderSettingsGetResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.ServeSettingsStatusResDTO;
import com.baomidou.mybatisplus.spring.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务人员/机构附属信息 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-20
 */
public interface IServeProviderSettingsService extends IService<ServeProviderSettings> {

    void add(Long id, Integer serveProviderType);

    /**
     * 设置服务范围
     * @param serveScopeSetReqDTO
     */
    void setServeScope(ServeScopeSetReqDTO serveScopeSetReqDTO);

    /**
     * 获取服务范围
     * @return
     */
    ServeProviderSettingsGetResDTO getServeScope();

    /**
     * 设置接单
     *
     * @param servePickUpReqDTO
     */
    void setPickUp(ServePickUpReqDTO servePickUpReqDTO);

    /**
     * 设置接单状态
     * @param id 服务人员/机构id
     * @param canPickUp 是否开启接单
     */
    void setPickUp(Long id, Integer canPickUp);

    /**
     * 获取设置状态
     * @return
     */
    ServeSettingsStatusResDTO getSettingStatus();

    ServeProviderSettings findById(Long id);


    /**
     * 标记已设置服务技能
     * @param currentUserId
     */
    void setHaveSkill(Long currentUserId);


    /**
     * 批量获取服务人员或机构所在城市编码
     * @param serveProviderIds
     * @return
     */
    Map<Long, String> findManyCityCodeOfServeProvider(List<Long> serveProviderIds);

}
