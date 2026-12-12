package com.itxinfei.housekeeping.market.handler;

import com.itxinfei.housekeeping.market.service.IActivityService;
import com.itxinfei.housekeeping.market.service.ICouponService;
import com.itxinfei.housekeeping.redis.annotations.Lock;
import com.itxinfei.housekeeping.redis.constants.RedisSyncQueueConstants;
import com.itxinfei.housekeeping.redis.sync.SyncManager;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

import static com.itxinfei.housekeeping.market.constants.RedisConstants.Formatter.*;
import static com.itxinfei.housekeeping.market.constants.RedisConstants.RedisKey.COUPON_SEIZE_SYNC_QUEUE_NAME;

@Component
@Slf4j
public class XxlJobHandler {

    @Resource
    private IActivityService activityService;

    @Resource
    private ICouponService couponService;

    @Resource
    private SyncManager syncManager;

    /**
     * 活动状态修改，
     * 1.活动进行中状态修改
     * 2.活动已失效状态修改
     * 每分钟执行一次
     */
    @XxlJob("updateActivityStatus")
    public void updateActivitySatus(){
        log.info("定时修改活动状态...");
        try {
            activityService.updateStatus();
        } catch (Exception e) {
            log.error("定时修改活动状态任务执行失败", e);
        }
    }

    /**
     * 已领取优惠券自动过期任务
     * 每小时执行一次
     */
    @XxlJob("processExpireCoupon")
    public void processExpireCoupon() {
        log.info("已领取优惠券自动过期任务...");
        try {
            couponService.processExpireCoupon();
        } catch (Exception e) {
            log.error("已领取优惠券自动过期任务执行失败", e);
        }
    }

    /**
     * 抢券成功结果同步任务：消费同步队列，把待落库的券写入 DB
     */
    @XxlJob("couponSeizeSyncJob")
    public void couponSeizeSyncJob() {
        syncManager.start(COUPON_SEIZE_SYNC_QUEUE_NAME, RedisSyncQueueConstants.STORAGE_TYPE_HASH, RedisSyncQueueConstants.MODE_SINGLE);
    }

    /**
     * 活动库存预热任务：待生效/进行中活动库存写入 Redis（不存在才写入）
     */
    @XxlJob("activityPreHeatStock")
    public void activityPreHeatStock() {
        log.info("活动库存预热任务...");
        try {
            activityService.preHeatStock();
        } catch (Exception e) {
            log.error("活动库存预热任务执行失败", e);
        }
    }


}
