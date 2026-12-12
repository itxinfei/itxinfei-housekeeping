package com.itxinfei.housekeeping.common.constants;

/**
 * 请求/响应header常量
 */
public class HeaderConstants {
    /**
     * 当前用户信息
     */
    public static final String USER_INFO = "USER-INFO";

    /**
     * 当前用户类型
     */
    public static final String USER_TYPE = "USER-TYPE";

    /**
     * 异常捕获标识位
     */
    public static final String EXCEPTION_CATCH_FLAG = "EXCEPTION-CATCH-FLAG";

    /**
     * 异常标识 1 - 未见异常
     */
    public static final String EXCEPTION_CATCH_FLAG_1 = "1";
    /**
     * 异常标识 2 - 异常
     */
    public static final String EXCEPTION_CATCH_FLAG_2 = "2";


    /**
     * 请求id
     */
    public static final String REQUEST_ID = "REQUEST-ID";

    /**
     * 请求来源标识，1:外界访问，2：内部访问
     */
    public static final String REQUEST_ORIGIN_FLAG = "REQUEST-ORIGIN-FLAG";

    /**
     * 访问来源标识 1： 外界访问
     */
    public static final String REQUEST_ORIGIN_FLAG_OUTSIDE = "1";

    /**
     * 访问来源标识 2：内部访问
     */
    public static final String REQUEST_ORIGIN_FLAG_INNER = "2";


    /**
     * 内部调用签名（HMAC-SHA256 十六进制），服务间调用防伪造/越权（GAP-API-003）
     */
    public static final String INNER_SIGN = "INNER-SIGN";

    /**
     * 内部调用时间戳（毫秒），用于限制签名重放窗口
     */
    public static final String INNER_TIMESTAMP = "INNER-TIMESTAMP";

    /**
     * 幂等令牌（客户端生成，重试时复用同一值；服务端按用户+接口维度防重复提交，GAP-API-004）
     */
    public static final String IDEMPOTENT_KEY = "IDEMPOTENT-KEY";
}
