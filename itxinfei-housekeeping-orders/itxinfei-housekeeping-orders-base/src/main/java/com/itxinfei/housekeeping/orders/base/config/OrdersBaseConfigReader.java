package com.itxinfei.housekeeping.orders.base.config;

import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 参数中心读取辅助（GAP-CFG-001）：orders 各子服务（manager/seize/dispatch/history）共享。
 * 业务代码统一经此读配置，未命中/异常走显式兜底值，禁止静默用 0。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class OrdersBaseConfigReader {

    @Resource
    private SysConfigApi sysConfigApi;

    /**
     * 读取整型配置
     *
     * @param key      配置键
     * @param cityCode 城市码，可为空
     * @param fallback 兜底值
     * @return 配置值或兜底值
     */
    public int getInt(String key, String cityCode, int fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (Exception e) {
            log.warn("读取配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }

    /**
     * 读取布尔配置
     *
     * @param key      配置键
     * @param cityCode 城市码，可为空
     * @param fallback 兜底值
     * @return 配置值或兜底值
     */
    public boolean getBool(String key, String cityCode, boolean fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            log.warn("读取配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }

    /**
     * 读取小数配置（如券分摊比例，精度 decimal(5,4)）
     */
    public java.math.BigDecimal getDecimal(String key, String cityCode, java.math.BigDecimal fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null || value.isBlank() ? fallback : new java.math.BigDecimal(value.trim());
        } catch (Exception e) {
            log.warn("读取小数配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }
}
