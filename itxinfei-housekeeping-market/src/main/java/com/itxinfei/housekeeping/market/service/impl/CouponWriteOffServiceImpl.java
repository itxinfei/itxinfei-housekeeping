package com.itxinfei.housekeeping.market.service.impl;

import com.itxinfei.housekeeping.market.model.domain.CouponWriteOff;
import com.itxinfei.housekeeping.market.mapper.CouponWriteOffMapper;
import com.itxinfei.housekeeping.market.service.ICouponWriteOffService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 优惠券核销表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-22
 */
@Service
public class CouponWriteOffServiceImpl extends ServiceImpl<CouponWriteOffMapper, CouponWriteOff> implements ICouponWriteOffService {


    @Override
    public Integer countByActivityId(Long activityId) {
        return lambdaQuery().eq(CouponWriteOff::getActivityId, activityId)
                .count().intValue();
    }

}
