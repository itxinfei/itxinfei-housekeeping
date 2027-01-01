package com.itxinfei.housekeeping.market.service;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.model.domain.Activity;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.market.model.dto.request.ActivityQueryForPageReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.ActivitySaveReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.ActivityInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.SeizeCouponInfoResDTO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-16
 */
public interface IActivityService extends IService<Activity> {

    /**
     * 分页查询活动
     *
     * @param activityQueryForPageReqDTO
     * @return
     */
    PageResult<ActivityInfoResDTO> queryForPage(ActivityQueryForPageReqDTO activityQueryForPageReqDTO);

    ActivityInfoResDTO queryById(Long id);

    /**
     * 活动保存
     *
     * @param activitySaveReqDTO
     */
    void save(ActivitySaveReqDTO activitySaveReqDTO);



    /**
     * 更新活动状态，
     * 1.已经进行中但是状态未修改的订单变为进行中
     * 2.
     */
    void updateStatus();

    /**
     * 活动作废
     * 1.活动变为作废
     * 2.活动中产生的未使用的优惠券作废
     */
    void revoke(Long id);

    /**
     * 用户端可领活动列表（待生效、进行中，未作废/失效）
     *
     * @param cityCode 当前用户城市编码，可空；传入时按活动城市范围过滤
     */
    List<SeizeCouponInfoResDTO> queryAvailableList(String cityCode);

    /**
     * 活动库存预热：把进行中/待生效活动的剩余库存写入 Redis 库存 Hash（GAP-MK-002）
     */
    void preHeatStock();
}
