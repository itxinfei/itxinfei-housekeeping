package com.itxinfei.housekeeping.mvc.config;

import com.itxinfei.housekeeping.mvc.aspect.IdempotentAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 幂等切面注册（GAP-API-004）
 *
 * <p>仅当 classpath 存在 {@link StringRedisTemplate} 时生效；无 Redis 的服务不会创建该切面。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Configuration
@ConditionalOnClass(StringRedisTemplate.class)
@EnableAspectJAutoProxy
@Slf4j
public class IdempotentConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public IdempotentAspect idempotentAspect(ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        log.debug("幂等切面实例化...");
        return new IdempotentAspect(redisTemplateProvider);
    }
}
