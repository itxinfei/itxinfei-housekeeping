package com.itxinfei.housekeeping.redis.config;

import com.itxinfei.housekeeping.redis.properties.RedisSyncProperties;
import com.itxinfei.housekeeping.redis.sync.impl.SyncManagerImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@EnableConfigurationProperties(RedisSyncProperties.class)
@Import(SyncManagerImpl.class)
public class RedisQueueSyncConfiguration {
}
