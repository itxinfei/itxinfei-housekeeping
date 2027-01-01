package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.foundations.model.domain.ServeSync;
import com.itxinfei.housekeeping.foundations.model.dto.request.ServeSyncUpdateReqDTO;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 服务同步表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-10
 */
public interface IServeSyncService extends IService<ServeSync> {
    /**
     * 根据服务项id更新
     *
     * @param serveItemId           服务项id
     * @param serveSyncUpdateReqDTO 服务同步更新数据
     */
    void updateByServeItemId(Long serveItemId, ServeSyncUpdateReqDTO serveSyncUpdateReqDTO);

    /**
     * 根据服务类型id更新
     *
     * @param serveTypeId           服务类型id
     * @param serveSyncUpdateReqDTO 服务同步更新数据
     */
    void updateByServeTypeId(Long serveTypeId, ServeSyncUpdateReqDTO serveSyncUpdateReqDTO);
}
