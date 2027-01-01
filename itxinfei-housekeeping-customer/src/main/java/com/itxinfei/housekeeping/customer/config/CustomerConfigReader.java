package com.itxinfei.housekeeping.customer.config;

import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 参数中心读取辅助（GAP-CFG-001）：业务代码统一经此读配置，未命中/异常走显式兜底值。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class CustomerConfigReader {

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
     * 读取十进制配置
     *
     * @param key      配置键
     * @param cityCode 城市码，可为空
     * @param fallback 兜底值
     * @return 配置值或兜底值
     */
    public BigDecimal getDecimal(String key, String cityCode, BigDecimal fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : new BigDecimal(value.trim());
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
    public boolean getBoolean(String key, String cityCode, boolean fallback) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            return value == null ? fallback : Boolean.parseBoolean(value.trim());
        } catch (Exception e) {
            log.warn("读取配置失败，使用兜底值：key={}, fallback={}", key, fallback, e);
            return fallback;
        }
    }
}
