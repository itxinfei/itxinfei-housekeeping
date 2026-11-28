package com.xinfei.orders.manager.porperties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author itxinfei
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
}