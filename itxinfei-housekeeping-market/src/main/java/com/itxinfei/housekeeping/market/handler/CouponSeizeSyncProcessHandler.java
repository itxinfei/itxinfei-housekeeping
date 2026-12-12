package com.itxinfei.housekeeping.market.handler;

import com.itxinfei.housekeeping.market.service.ICouponService;
import com.itxinfei.housekeeping.redis.handler.SyncProcessHandler;
import com.itxinfei.housekeeping.redis.model.SyncMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 抢券成功结果同步处理器：把同步队列中待落库的券写入 DB（GAP-MK-002）
 * 队列 hashKey=用户id，hashValue=活动id
 */
@Component("COUPON:SEIZE:SYNC")
@Slf4j
public class CouponSeizeSyncProcessHandler implements SyncProcessHandler<Object> {

    @Resource
    private ICouponService couponService;

    @Override
    public void batchProcess(List<SyncMessage<Object>> multiData) {
        throw new RuntimeException("不支持批量处理");
    }

    @Override
    public void singleProcess(SyncMessage<Object> singleData) {
        // key=用户id，value=活动id
        Long userId = Long.valueOf(singleData.getKey());
        String activityValue = singleData.getValue() == null ? null : singleData.getValue().toString();
        if (activityValue == null || activityValue.isEmpty()) {
            log.warn("[抢券同步] 活动id为空，消息={}", singleData);
            return;
        }
        Long activityId = Long.valueOf(activityValue);
        log.info("[抢券同步] 开始落库 userId={}, activityId={}", userId, activityId);
        couponService.saveSeizedCoupon(activityId, userId);
    }
}
