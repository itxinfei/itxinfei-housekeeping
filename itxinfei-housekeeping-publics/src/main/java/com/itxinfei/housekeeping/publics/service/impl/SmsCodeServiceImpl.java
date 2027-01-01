package com.itxinfei.housekeeping.publics.service.impl;

import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.common.constants.CommonRedisConstants;
import com.itxinfei.housekeeping.common.enums.SmsBussinessTypeEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.publics.model.dto.request.SmsCodeSendReqDTO;
import com.itxinfei.housekeeping.publics.service.ISmsCodeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 短信验证码服务。
 *
 * <p>当前为<b>测试假实现</b>：验证码固定 {@link #TEST_VERIFY_CODE}，不接真实短信平台；
 * 频率间隔、单日上限、连续错误锁定等规则已按规格（04 服务人员端 WK-AUTH-001）落地，
 * 阈值经参数中心读取、未命中走兜底默认值。接真实通道时仅替换验证码生成与下发动作。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
@Slf4j
public class SmsCodeServiceImpl implements ISmsCodeService {

    /** 中国大陆手机号：1 开头，第二位 3-9，共 11 位 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /** 测试固定验证码（真实通道接入后移除） */
    private static final String TEST_VERIFY_CODE = "123456";
    /** 验证码有效期 5 分钟 */
    private static final int VERIFY_CODE_TTL_SECONDS = 300;
    /** 单日计数 TTL 兜底（到次日自然失效） */
    private static final long DAILY_COUNT_TTL_SECONDS = 86400L;
    /** 连续失败计数 TTL（与锁定窗口对齐） */
    private static final long FAIL_COUNT_TTL_MINUTES = 10L;
    /** 锁定时长：规格要求连续错误 5 次锁定 10 分钟 */
    private static final long LOCK_MINUTES = 10L;

    private static final String CFG_INTERVAL_SECONDS = "auth.sms.intervalSeconds";
    private static final String CFG_DAILY_LIMIT = "auth.sms.dailyLimit";
    private static final String CFG_FAIL_LOCK_TIMES = "auth.login.failLockTimes";

    private static final int DEFAULT_INTERVAL_SECONDS = 60;
    private static final int DEFAULT_DAILY_LIMIT = 10;
    private static final int DEFAULT_FAIL_LOCK_TIMES = 5;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private SysConfigApi sysConfigApi;

    @Override
    public void smsCodeSend(SmsCodeSendReqDTO req) {
        String phone = trim(req == null ? null : req.getPhone());
        String typeStr = trim(req == null ? null : req.getBussinessType());
        if (StringUtils.isEmpty(phone) || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new BadRequestException("请输入正确的手机号");
        }
        if (StringUtils.isEmpty(typeStr)) {
            throw new BadRequestException("业务类型不能为空");
        }
        SmsBussinessTypeEnum type = resolveType(typeStr);
        String suffix = suffix(phone, type);

        // 1. 锁定中不允许再发
        if (hasKey(CommonRedisConstants.RedisKey.CODE_LOCK, suffix)) {
            throw new BadRequestException("验证码错误次数过多，请稍后再试");
        }
        // 2. 发送间隔限制
        int intervalSeconds = readInt(CFG_INTERVAL_SECONDS, DEFAULT_INTERVAL_SECONDS);
        if (hasKey(CommonRedisConstants.RedisKey.CODE_INTERVAL, suffix)) {
            throw new BadRequestException("验证码发送过于频繁，请稍后再试");
        }
        // 3. 单日条数上限
        int dailyLimit = readInt(CFG_DAILY_LIMIT, DEFAULT_DAILY_LIMIT);
        String dailyKey = key(CommonRedisConstants.RedisKey.CODE_DAILY_COUNT, suffix);
        int dailyCount = parseIntSafe(redisTemplate.opsForValue().get(dailyKey));
        if (dailyCount >= dailyLimit) {
            throw new BadRequestException("今日验证码发送次数已达上限");
        }

        // 4. 生成并落库验证码（假实现：固定 123456；todo 接短信平台下发）
        log.info("向手机号{}发送验证码{}", phone, TEST_VERIFY_CODE);
        redisTemplate.opsForValue().set(key(CommonRedisConstants.RedisKey.VERIFY_CODE, suffix),
                TEST_VERIFY_CODE, VERIFY_CODE_TTL_SECONDS, TimeUnit.SECONDS);
        // 间隔标记
        redisTemplate.opsForValue().set(key(CommonRedisConstants.RedisKey.CODE_INTERVAL, suffix),
                "1", intervalSeconds, TimeUnit.SECONDS);
        // 当日计数 +1，首次写入设兜底 TTL
        Long current = redisTemplate.opsForValue().increment(dailyKey);
        if (current != null && current == 1L) {
            redisTemplate.expire(dailyKey, DAILY_COUNT_TTL_SECONDS, TimeUnit.SECONDS);
        }
        // 重新发送视为刷新失败状态
        redisTemplate.delete(key(CommonRedisConstants.RedisKey.CODE_FAIL_COUNT, suffix));
    }

    @Override
    public boolean verify(String phone, SmsBussinessTypeEnum bussinessType, String verifyCode) {
        if (StringUtils.isEmpty(phone) || bussinessType == null || StringUtils.isEmpty(verifyCode)) {
            return false;
        }
        String suffix = suffix(phone, bussinessType);

        // 锁定期内一律拒绝
        if (hasKey(CommonRedisConstants.RedisKey.CODE_LOCK, suffix)) {
            return false;
        }

        String codeInRedis = redisTemplate.opsForValue()
                .get(key(CommonRedisConstants.RedisKey.VERIFY_CODE, suffix));
        boolean success = verifyCode.equals(codeInRedis);

        if (success) {
            // 校验通过：验证码一次性失效，并清理失败/锁定状态
            redisTemplate.delete(key(CommonRedisConstants.RedisKey.VERIFY_CODE, suffix));
            redisTemplate.delete(key(CommonRedisConstants.RedisKey.CODE_FAIL_COUNT, suffix));
            redisTemplate.delete(key(CommonRedisConstants.RedisKey.CODE_LOCK, suffix));
            return true;
        }

        // 失败：累计错误次数，达阈值锁定
        int lockTimes = readInt(CFG_FAIL_LOCK_TIMES, DEFAULT_FAIL_LOCK_TIMES);
        String failKey = key(CommonRedisConstants.RedisKey.CODE_FAIL_COUNT, suffix);
        Long fails = redisTemplate.opsForValue().increment(failKey);
        if (fails == null) {
            fails = 1L;
        }
        redisTemplate.expire(failKey, FAIL_COUNT_TTL_MINUTES, TimeUnit.MINUTES);
        if (fails >= lockTimes) {
            redisTemplate.opsForValue().set(key(CommonRedisConstants.RedisKey.CODE_LOCK, suffix),
                    "1", LOCK_MINUTES, TimeUnit.MINUTES);
            redisTemplate.delete(failKey);
        }
        return false;
    }

    /** 按业务类型编码字符串解析枚举，非法值拒绝 */
    private SmsBussinessTypeEnum resolveType(String typeStr) {
        for (SmsBussinessTypeEnum type : SmsBussinessTypeEnum.values()) {
            if (String.valueOf(type.getType()).equals(typeStr.trim())) {
                return type;
            }
        }
        throw new BadRequestException("业务类型不合法");
    }

    private String suffix(String phone, SmsBussinessTypeEnum type) {
        return phone + "_" + type.getType();
    }

    private String key(String template, String suffix) {
        return String.format(template, suffix);
    }

    private boolean hasKey(String template, String suffix) {
        Boolean exists = redisTemplate.hasKey(key(template, suffix));
        return Boolean.TRUE.equals(exists);
    }

    private int readInt(String configKey, int fallback) {
        try {
            String value = sysConfigApi.get(configKey, null);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (Exception e) {
            log.warn("读取短信配置失败，使用兜底值：key={}, fallback={}", configKey, fallback, e);
            return fallback;
        }
    }

    private static int parseIntSafe(String value) {
        if (StringUtils.isEmpty(value)) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
