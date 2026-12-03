package com.itxinfei.xfjz.trade.annotation;

import com.itxinfei.xfjz.api.trade.enums.PayChannelEnum;

import java.lang.annotation.*;

/**
 * @author itxinfei
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented //标记注解
public @interface PayChannel {

    PayChannelEnum type();

}