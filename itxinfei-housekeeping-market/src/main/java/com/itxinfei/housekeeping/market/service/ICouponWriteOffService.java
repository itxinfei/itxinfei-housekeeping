package com.itxinfei.housekeeping.market.service;

import com.itxinfei.housekeeping.market.model.domain.CouponWriteOff;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 优惠券核销表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-22
 */
public interface ICouponWriteOffService extends IService<CouponWriteOff> {


    /**
     * 根据获取活动id统计核销量
     * @param activityId
     * @return
     */
    Integer countByActivityId(Long activityId);
}
