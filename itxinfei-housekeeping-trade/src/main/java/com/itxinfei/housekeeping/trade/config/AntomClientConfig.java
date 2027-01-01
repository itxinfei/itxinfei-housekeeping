package com.itxinfei.housekeeping.trade.config;

import cn.hutool.core.util.StrUtil;
import com.alipay.global.api.AlipayClient;
import com.alipay.global.api.DefaultAlipayClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.Resource;

/**
 * Antom SDK 客户端装配。
 * <p>
 * 签名与验签全部在服务端完成：商户私钥只在这里出现，前端与二维码内容里不出现任何密钥。
 * clientId 缺失时不装配 Bean，ANTOM 渠道会明确抛出"未配置"，而不是带着空凭据去调网关。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "xinfei.antom", name = "client-id")
public class AntomClientConfig {

    @Resource
    private AntomPayProperties antomPayProperties;

    @Bean("antomAlipayClient")
    public AlipayClient antomAlipayClient() {
        if (StrUtil.isBlank(this.antomPayProperties.getMerchantPrivateKey())
                || StrUtil.isBlank(this.antomPayProperties.getAntomPublicKey())) {
            throw new IllegalStateException("Antom 已配置 client-id，但缺少 merchant-private-key 或 antom-public-key，拒绝启动");
        }
        log.info("Antom 客户端装配：gateway={}, clientId={}", this.antomPayProperties.getGatewayUrl(),
                this.antomPayProperties.getClientId());
        return new DefaultAlipayClient(this.antomPayProperties.getGatewayUrl(),
                this.antomPayProperties.getMerchantPrivateKey(),
                this.antomPayProperties.getAntomPublicKey(),
                this.antomPayProperties.getClientId());
    }
}
