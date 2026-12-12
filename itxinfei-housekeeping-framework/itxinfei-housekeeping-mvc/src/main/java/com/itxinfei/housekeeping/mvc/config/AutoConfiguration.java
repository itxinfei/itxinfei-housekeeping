package com.itxinfei.housekeeping.mvc.config;

import com.itxinfei.housekeeping.mvc.handler.RequestIdHandlerImpl;
import com.itxinfei.housekeeping.mvc.handler.UserInfoHandlerImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RequestIdHandlerImpl.class, UserInfoHandlerImpl.class, IdempotentConfiguration.class})
public class AutoConfiguration {
}
