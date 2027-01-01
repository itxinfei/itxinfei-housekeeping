package com.itxinfei.housekeeping.trade.config;

import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.common.constants.UserType;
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
 * @author itxinfei（心飞为你飞）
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

    /**
     * 售后窗口（日）兜底
     */
    private static final int AFTER_SALE_DAYS_FALLBACK = 3;

    /**
     * 结算最低金额兜底（元）
     */
    private static final BigDecimal MIN_AMOUNT_FALLBACK = new BigDecimal("1.00");

    /**
     * 结算周期兜底
     */
    private static final String CYCLE_FALLBACK = "HALF_MONTH";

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

    /**
     * 读取售后窗口天数（完成后多久才计入结算，避开售后期退款）。
     */
    public int getAfterSaleDays() {
        try {
            String value = sysConfigApi.get("settle.afterSaleDays", null);
            return value == null || value.trim().isEmpty() ? AFTER_SALE_DAYS_FALLBACK : Integer.parseInt(value.trim());
        } catch (Exception e) {
            log.warn("读取售后窗口失败，使用兜底：{}", AFTER_SALE_DAYS_FALLBACK, e);
            return AFTER_SALE_DAYS_FALLBACK;
        }
    }

    /**
     * 读取结算最低金额（低于此额累积到下期）。
     */
    public BigDecimal getMinAmount() {
        try {
            String value = sysConfigApi.get("settle.minAmount", null);
            return value == null || value.trim().isEmpty() ? MIN_AMOUNT_FALLBACK : new BigDecimal(value.trim());
        } catch (Exception e) {
            log.warn("读取结算最低金额失败，使用兜底：{}", MIN_AMOUNT_FALLBACK, e);
            return MIN_AMOUNT_FALLBACK;
        }
    }

    /**
     * 结算开关：false 时 Job 直接跳过。
     */
    public boolean isSettleEnabled() {
        try {
            String value = sysConfigApi.get("settle.enabled", null);
            return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            log.warn("读取结算开关失败，按启用处理", e);
            return true;
        }
    }

    /**
     * 结算周期：WEEK / HALF_MONTH / MONTH，未命中回退半月。
     */
    public String getCycle() {
        try {
            String value = sysConfigApi.get("settle.cycle", null);
            if (value == null || value.trim().isEmpty()) {
                return CYCLE_FALLBACK;
            }
            String cycle = value.trim();
            if ("WEEK".equals(cycle) || "HALF_MONTH".equals(cycle) || "MONTH".equals(cycle)) {
                return cycle;
            }
            log.warn("结算周期配置非法，使用兜底：value={}, fallback={}", value, CYCLE_FALLBACK);
            return CYCLE_FALLBACK;
        } catch (Exception e) {
            log.warn("读取结算周期失败，使用兜底：{}", CYCLE_FALLBACK, e);
            return CYCLE_FALLBACK;
        }
    }

    /**
     * 券分摊额是否不得超过本单佣金（20 §4.3 红线3，默认 true）。
     * 注意：只影响计算规则开关，不读比例——比例一律取支付时快照（红线1）。
     */
    public boolean isCapByCommission() {
        return readBoolean("commission.couponShare.capByCommission", true);
    }

    /**
     * 机构应结为负时是否结转下期（20 §4.3 红线4，默认 true）。
     * 本期结算实现：负净额单不出且不回写已结算，下周期重扫天然完成结转；该开关先就位备用。
     */
    public boolean isCarryForward() {
        return readBoolean("commission.couponShare.carryForward", true);
    }

    private boolean readBoolean(String key, boolean fallback) {
        try {
            String value = sysConfigApi.get(key, null);
            return value == null || value.trim().isEmpty() ? fallback : Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            log.warn("读取布尔配置失败，使用兜底：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }
}
