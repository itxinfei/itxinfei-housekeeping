package com.itxinfei.housekeeping.trade.annotation;

import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;

import java.lang.annotation.*;

/**
 * @author itxinfei（心飞为你飞）
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented //标记注解
public @interface PayChannel {

    PayChannelEnum type();

}