package com.itxinfei.housekeeping.foundations.config;

import com.itxinfei.housekeeping.common.utils.JwtTool;
import com.itxinfei.housekeeping.foundations.properties.ApplicaitonProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.Resource;

/**
 * @author itxinfei（心飞为你飞）
 */
@Configuration
public class JwtConfiguration {

    @Resource
    private ApplicaitonProperties applicaitonProperties;

    @Bean
    public JwtTool jwtTool() {
        return new JwtTool(applicaitonProperties.getJwtKey());
    }
}
