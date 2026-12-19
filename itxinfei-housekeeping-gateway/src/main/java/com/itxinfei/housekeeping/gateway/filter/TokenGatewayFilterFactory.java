package com.itxinfei.housekeeping.gateway.filter;

import com.itxinfei.housekeeping.gateway.properties.ApplicationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * @author itxinfei
 */
@Component
public class TokenGatewayFilterFactory extends AbstractGatewayFilterFactory<Object> {

    @Resource
    private ApplicationProperties applicationProperties;

    public TokenGatewayFilterFactory() {
    }

    @Override
    public GatewayFilter apply(Object config) {
        return new TokenFilter(applicationProperties);
    }
}
