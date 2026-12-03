package com.itxinfei.xfjz.config;

import com.itxinfei.xfjz.common.handler.RequestIdHandler;
import com.itxinfei.xfjz.common.handler.UserInfoHandler;
import com.itxinfei.xfjz.interceptor.FeignInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Configuration
@EnableFeignClients(basePackages = "com.itxinfei.xfjz.api")
@Import({com.itxinfei.xfjz.utils.MyQueryMapEncoder.class})
@ConditionalOnProperty(prefix = "feign", name = "enable", havingValue = "true")
public class ClientScanConfiguration {

    @Bean
    public FeignInterceptor feignInterceptor(UserInfoHandler userInfoHandler,
                                             RequestIdHandler requestIdHandler,
                                             @Value("${xinfei.inner.sign.secret:}") String innerSignSecret,
                                             @Value("${xinfei.inner.sign.enabled:true}") boolean innerSignEnabled){
        return new FeignInterceptor(userInfoHandler, requestIdHandler, innerSignSecret, innerSignEnabled);
    }


}
