package com.itxinfei.housekeeping.gateway.config;

import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * sa-token 响应式网关配置
 *
 * @author itxinfei（心飞为你飞）
 */
@Configuration
public class SaTokenConfigure {

    /**
     * 注册 sa-token 全局过滤器，仅用于建立响应式上下文，登录鉴权在 TokenFilter 中完成
     *
     * @return SaReactorFilter
     */
    @Bean
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                .setAuth(obj -> {
                });
    }
}
