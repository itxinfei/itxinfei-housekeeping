package com.itxinfei.housekeeping.orders.seize.service;

import com.itxinfei.housekeeping.redis.constants.RedisSyncQueueConstants;
import com.itxinfei.housekeeping.redis.sync.SyncManager;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import jakarta.annotation.Resource;

import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORERS_SEIZE_SYNC_QUEUE_NAME;

@SpringBootTest
@Slf4j
public class SeizeSyncTest {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SeizeSyncTest.class);

    @Resource
    private SyncManager syncManager;

    @Resource
    private RedisTemplate redisTemplate;

    @Test
    public void testSync() {
        try {
            syncManager.start(ORERS_SEIZE_SYNC_QUEUE_NAME, RedisSyncQueueConstants.STORAGE_TYPE_HASH, RedisSyncQueueConstants.MODE_SINGLE);
        }catch (Exception e){
            log.error("testSync", e);
        }
    }

}
