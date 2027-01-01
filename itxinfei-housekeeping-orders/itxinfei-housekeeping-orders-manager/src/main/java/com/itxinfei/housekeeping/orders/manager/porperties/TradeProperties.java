package com.itxinfei.housekeeping.orders.manager.porperties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author itxinfei（心飞为你飞）
 */
@Data
@Component
@ConfigurationProperties(prefix = "xinfei.trade")
public class TradeProperties {

    /**
     * 支付宝商户id
     */
    private Long aliEnterpriseId;

    /**
     * 微信支付商户id
     */
    private Long wechatEnterpriseId;

    /**
     * 线下收款（现金/对公转账）内部商户标识。
     * 交易域按 enterpriseId 查 pay_channel 配置，线下渠道没有真实商户号，用一个平台内部固定值占位。
     */
    private Long offlineEnterpriseId = 1000001L;

    /**
     * 模拟支付（MOCK）内部商户标识，与 pay_channel 的 MOCK 行对齐。
     * 仅测试环境使用，不产生真实扣款。
     */
    private Long mockEnterpriseId = 1000002L;

    /**
     * Antom 跨境收单内部商户标识，与 pay_channel 的 ANTOM 行对齐。
     * Antom 的 clientId 是字符串，落 pay_channel.app_id；这里只用内部数字标识走原有的 Long 查询契约。
     */
    private Long antomEnterpriseId = 1000003L;
}