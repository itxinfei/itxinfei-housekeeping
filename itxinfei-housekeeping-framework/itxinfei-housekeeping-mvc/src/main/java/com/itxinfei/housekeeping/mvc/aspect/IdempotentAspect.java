package com.itxinfei.housekeeping.mvc.aspect;

import com.itxinfei.housekeeping.common.annotation.Idempotent;
import com.itxinfei.housekeeping.common.constants.HeaderConstants;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.utils.AspectUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.mvc.utils.RequestUtils;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 幂等切面（GAP-API-004）：按「用户 + 接口 + 业务键」维度写入 Redis 键，重复提交直接拒绝。
 *
 * <p>幂等键取值优先级：请求头 {@code IDEMPOTENT-KEY}（客户端生成并在重试时复用）&gt; 注解 {@code keySpel}。
 * 两者均缺失时不启用幂等（记录 warn 后放行），避免出现「看似启用、实际不防」的假防护。</p>
 *
 * <p>Redis 不可用时降级放行并告警，不阻断业务主链路。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Aspect
@Slf4j
public class IdempotentAspect {

    /**
     * 幂等键前缀
     */
    private static final String KEY_PREFIX = "idm:";

    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;

    public IdempotentAspect(ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        this.redisTemplateProvider = redisTemplateProvider;
    }

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint pjp, Idempotent idempotent) throws Throwable {
        StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
        if (redisTemplate == null) {
            log.warn("幂等切面未找到 StringRedisTemplate，已降级放行");
            return pjp.proceed();
        }

        HttpServletRequest request = RequestUtils.getRequest();
        if (request == null) {
            return pjp.proceed();
        }

        String digest = resolveDigest(pjp, idempotent);
        if (StringUtils.isEmpty(digest)) {
            log.warn("幂等注解未提供 keySpel 且请求头无 {}，本次不启用幂等，uri={}",
                    HeaderConstants.IDEMPOTENT_KEY, request.getRequestURI());
            return pjp.proceed();
        }

        String key = buildKey(request, digest);
        try {
            Boolean first = redisTemplate.opsForValue()
                    .setIfAbsent(key, String.valueOf(System.currentTimeMillis()),
                            idempotent.expireSeconds(), TimeUnit.SECONDS);
            if (Boolean.FALSE.equals(first)) {
                log.info("命中幂等键，拒绝重复提交 key={}", key);
                throw new BadRequestException(idempotent.message());
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            // Redis 故障时降级放行，保证业务主链路可用
            log.warn("幂等键写入失败，降级放行 key={}", key, e);
        }
        return pjp.proceed();
    }

    /**
     * 解析幂等业务键：请求头 IDEMPOTENT-KEY 优先，其次注解 keySpel 表达式
     */
    private String resolveDigest(ProceedingJoinPoint pjp, Idempotent idempotent) {
        String headerToken = RequestUtils.getValueFromHeader(HeaderConstants.IDEMPOTENT_KEY);
        if (StringUtils.isNotEmpty(headerToken)) {
            return headerToken.trim();
        }
        String keySpel = idempotent.keySpel();
        if (StringUtils.isEmpty(keySpel)) {
            return null;
        }
        try {
            return AspectUtils.parse(keySpel, AspectUtils.getMethod(pjp), pjp.getArgs());
        } catch (Exception e) {
            log.warn("幂等 keySpel 解析失败，本次不启用幂等 spel={}", keySpel, e);
            return null;
        }
    }

    /**
     * 组装幂等键：用户类型:用户id:HTTP方法:URI:业务键
     */
    private String buildKey(HttpServletRequest request, String digest) {
        CurrentUserInfo user = UserContext.currentUser();
        String userType = user == null || user.getUserType() == null ? "0" : String.valueOf(user.getUserType());
        String userId = user == null || user.getId() == null ? "anon" : String.valueOf(user.getId());
        return KEY_PREFIX + userType + ":" + userId + ":" + request.getMethod()
                + ":" + request.getRequestURI() + ":" + digest;
    }
}
