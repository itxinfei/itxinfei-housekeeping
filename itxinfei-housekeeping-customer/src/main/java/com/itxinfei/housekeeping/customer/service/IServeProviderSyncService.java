package com.itxinfei.housekeeping.customer.service;

import com.itxinfei.housekeeping.customer.model.domain.ServeProviderInfo;
import com.itxinfei.housekeeping.customer.model.domain.ServeProviderSync;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 评分同步列表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-07
 */
public interface IServeProviderSyncService extends IService<ServeProviderSync> {

    int add(Long id, Integer serveProviderType);

    /**
     * 更新评分
     * @param id
     * @param evaluationScore
     */
    void updateScore(Long id, Double evaluationScore);



}
