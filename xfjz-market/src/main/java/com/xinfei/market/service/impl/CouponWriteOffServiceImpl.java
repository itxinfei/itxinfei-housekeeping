package com.xinfei.market.service.impl;

import com.xinfei.market.model.domain.CouponWriteOff;
import com.xinfei.market.mapper.CouponWriteOffMapper;
import com.xinfei.market.service.ICouponWriteOffService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 优惠券核销表 服务实现类
 * </p>
 *
 * @author itxinfei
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
