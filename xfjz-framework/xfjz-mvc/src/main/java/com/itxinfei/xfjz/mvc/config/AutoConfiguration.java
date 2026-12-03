package com.itxinfei.xfjz.mvc.config;

import com.itxinfei.xfjz.mvc.handler.RequestIdHandlerImpl;
import com.itxinfei.xfjz.mvc.handler.UserInfoHandlerImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RequestIdHandlerImpl.class, UserInfoHandlerImpl.class, IdempotentConfiguration.class})
public class AutoConfiguration {
}
