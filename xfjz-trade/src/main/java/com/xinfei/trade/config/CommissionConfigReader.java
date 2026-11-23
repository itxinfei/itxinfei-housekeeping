package com.xinfei.trade.config;

import com.xinfei.api.foundations.SysConfigApi;
import com.xinfei.common.constants.UserType;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 佣金率读取辅助（Sprint4 S4-A2，GAP-SET-001）。
 *
 * <p>佣金率唯一真源在参数中心，存小数（0.15 = 15%），禁止 /100 折算；
 * 遗留 DTO 百分数字段与 {@code RegionUtils.calculateCommissionRate} 已废弃，业务代码不得再读。</p>
 *
 * @author itxinfei
 */
@Slf4j
@Component
public class CommissionConfigReader {

    /**
     * 个体默认佣金率兜底（与 ConfigKeyDefinition 种子值一致）
     */
    private static final BigDecimal STAFF_RATE_FALLBACK = new BigDecimal("0.15");

    /**
     * 机构默认佣金率兜底
     */
    private static final BigDecimal INSTITUTION_RATE_FALLBACK = new BigDecimal("0.10");

    @Resource
    private SysConfigApi sysConfigApi;

    /**
     * 按主体类型读取佣金率（小数）。
     *
     * @param subjectType 主体类型：2 个体 / 3 机构（UserType）
     * @param cityCode    城市码，可为空
     * @return 佣金率小数，未命中/异常走显式兜底
     */
    public BigDecimal getRate(Integer subjectType, String cityCode) {
        boolean institution = UserType.INSTITUTION == subjectType;
        String key = institution ? "commission.institution.rate" : "commission.staff.rate";
        BigDecimal fallback = institution ? INSTITUTION_RATE_FALLBACK : STAFF_RATE_FALLBACK;
        try {
            String value = sysConfigApi.get(key, cityCode);
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            BigDecimal rate = new BigDecimal(value.trim());
            // 防 100 倍错误：误配成百分数（>1）时拦截并回退兜底，不按错误值算佣金
            if (rate.compareTo(BigDecimal.ONE) > 0) {
                log.warn("佣金率配置大于 1，疑似百分数误配，使用兜底：key={}, value={}, fallback={}", key, value, fallback);
                return fallback;
            }
            return rate;
        } catch (Exception e) {
            log.warn("读取佣金率失败，使用兜底：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }
}
