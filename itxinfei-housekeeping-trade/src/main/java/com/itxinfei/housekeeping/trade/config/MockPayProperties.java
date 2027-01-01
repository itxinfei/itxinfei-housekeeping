package com.itxinfei.housekeeping.trade.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 模拟支付渠道配置（仅 MOCK 渠道使用，不参与真实收款）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "xinfei.mock")
public class MockPayProperties {

    /**
     * 收银台页面基地址：必须是从扫码设备（手机）能访问到的地址，
     * 一般是网关或 trade 服务的内网地址，如 http://192.168.20.88:11505
     */
    private String payBaseUrl = "http://192.168.20.88:11505";

    /**
     * 回调签名密钥（HMAC-SHA256），仅测试用途
     */
    private String secret = "itxinfei-housekeeping-mock-secret";

    /**
     * 支付链接有效期（秒），超过后回调按过期拒绝
     */
    private long expireSeconds = 600L;
}
