package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeSimpleResDTO;

import java.util.List;

/**
 * @author itxinfei（心飞为你飞）
 */
public interface ServeAggregationService {

    /**
     * 查询服务列表
     *
     * @param cityCode    城市编码
     * @param serveTypeId 服务类型id
     * @param keyword     关键词
     * @return 服务列表
     */
    List<ServeSimpleResDTO> findServeList(String cityCode, Long serveTypeId, String keyword);
}
