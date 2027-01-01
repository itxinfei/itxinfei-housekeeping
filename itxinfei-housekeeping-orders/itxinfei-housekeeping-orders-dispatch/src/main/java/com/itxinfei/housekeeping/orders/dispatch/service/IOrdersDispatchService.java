package com.itxinfei.housekeeping.orders.dispatch.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersDispatch;
import com.itxinfei.housekeeping.orders.dispatch.enums.DispatchStrategyEnum;
import com.itxinfei.housekeeping.orders.dispatch.model.dto.ServeProviderDTO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 派单池 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
public interface IOrdersDispatchService extends IService<OrdersDispatch> {


    /**
     * 派单接口
     * @param id
     */
    void dispatch(Long id);


    /**
     * 批量向派单池中添加派单信息
     *
     * @param ordersDispatch
     * @return
     */
//    void batchAdd(List<OrdersDispatch> ordersDispatch);


    /**
     * 转人工派单
     *
     * @param id
     */
//    void transferManual(Long id);

    /**
     * 批量删除派单
     *
     * @param ids
     * @return
     */
//    int batchDeleteByIds(List<Long> ids);

    /**
     *  查询符合条件的服务人员或机构
     * @param cityCode 城市编码
     * @param serveItemId 服务项id
     * @param maxDistance 派单最大限制距离
     * @param serveTime 服务时间格式yyyyMMddHH 数字格式
     * @param dispatchStrategyEnum 派单策略，距离优先策略、最少接单策略、
     * @param lon
     * @param lat
     * @param limit
     * @return
     */
    /**
     * 查询符合条件的服务人员或机构，排除本轮已尝试过的名单（GAP-DISP-003）；
     * 个人/机构分别按区域配置半径检索（GAP-DISP-002），候选池读参数中心，返回按每轮人数截断（GAP-DISP-005）
     *
     * @param excludeProviderIds 需排除的服务人员/机构 id
     * @param regionConfig       区域调度配置（个人/机构服务半径）
     */
    List<ServeProviderDTO> searchDispatchInfo(String cityCode, long serveItemId, int serveTime, DispatchStrategyEnum dispatchStrategyEnum, Double lon, Double lat, int limit, Set<Long> excludeProviderIds, com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO regionConfig);


}
