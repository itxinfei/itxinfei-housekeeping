package com.itxinfei.housekeeping.interceptor;

import java.lang.reflect.Method;

/**
 * Seata 全局事务 XID 读取工具。
 *
 * <p>为什么用反射：itxinfei-housekeeping-api 被全部服务依赖，但只有接了 seata starter 的服务（orders 系、market）
 * 运行时才有 {@code io.seata.core.context.RootContext}。直接引用会导致未接 Seata 的服务
 * （customer/foundations/trade/publics 等）在发起 Feign 调用时抛 {@code NoClassDefFoundError}。
 * 这里做一次性探测：有 Seata 就透传 XID，没有就返回 null，不影响原有请求头。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public final class SeataXidUtils {

    /**
     * Seata 事务上下文 header 名（与 RootContext.KEY_XID 一致）
     */
    public static final String HEADER_XID = "TX_XID";

    private static final Method GET_XID_METHOD = resolveGetXidMethod();

    private SeataXidUtils() {
    }

    private static Method resolveGetXidMethod() {
        try {
            Class<?> clazz = Class.forName("io.seata.core.context.RootContext");
            return clazz.getMethod("getXID");
        } catch (Throwable ignore) {
            // 运行环境中没有 Seata（未引 starter），不透传
            return null;
        }
    }

    /**
     * 取当前线程绑定的全局事务 XID；不在全局事务中或未接入 Seata 时返回 null。
     *
     * @return XID 或 null
     */
    public static String currentXid() {
        if (GET_XID_METHOD == null) {
            return null;
        }
        try {
            Object xid = GET_XID_METHOD.invoke(null);
            return xid == null ? null : xid.toString();
        } catch (Throwable ignore) {
            return null;
        }
    }
}
