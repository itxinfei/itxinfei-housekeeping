package com.itxinfei.xfjz.orders.base.utils;

import com.itxinfei.xfjz.common.utils.DateUtils;
import com.itxinfei.xfjz.common.utils.NumberUtils;

import java.time.LocalDateTime;

public class ServeTimeUtils {

    /**
     * 获取服务时间，用来处理抢单和派单的时间冲突问题
     *
     * @param serveStartTime
     * @return
     */
    public static int getServeTimeInt(LocalDateTime serveStartTime) {
        return NumberUtils.parseInt(DateUtils.format(serveStartTime, "yyyyMMddHH"));
    }
}
