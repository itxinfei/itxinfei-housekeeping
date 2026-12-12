package com.itxinfei.housekeeping.common.constants;

public class CommonRedisConstants {

    public static class RedisKey {
        /**
         * 手机短信验证码，format: phone + bussinessType
         */
        public static final String VERIFY_CODE = "PHONE:CODE:VERIFY_CODE_%s";
        /**
         * 发送间隔标记（同号两次发送最小间隔内存在），format: phone + bussinessType
         */
        public static final String CODE_INTERVAL = "PHONE:CODE:INTERVAL_%s";
        /**
         * 当日已发送条数计数，format: phone + bussinessType
         */
        public static final String CODE_DAILY_COUNT = "PHONE:CODE:DAILY_COUNT_%s";
        /**
         * 连续校验失败次数计数，format: phone + bussinessType
         */
        public static final String CODE_FAIL_COUNT = "PHONE:CODE:FAIL_COUNT_%s";
        /**
         * 校验失败锁定标记（锁定期内存在），format: phone + bussinessType
         */
        public static final String CODE_LOCK = "PHONE:CODE:LOCK_%s";
        /**
         * 通知类短信最近一条下发留痕，format: phone（假通道排查用，接真实通道后改落库表）
         */
        public static final String NOTIFY_LAST = "PHONE:NOTIFY:LAST_%s";
    }
}
