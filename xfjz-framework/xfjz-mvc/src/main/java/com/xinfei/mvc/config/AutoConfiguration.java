package com.xinfei.mvc.config;

import com.xinfei.mvc.handler.RequestIdHandlerImpl;
import com.xinfei.mvc.handler.UserInfoHandlerImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RequestIdHandlerImpl.class, UserInfoHandlerImpl.class, IdempotentConfiguration.class})
public class AutoConfiguration {
}
