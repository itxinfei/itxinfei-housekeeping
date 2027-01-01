package com.itxinfei.housekeeping.foundations.constants;

/**
 * 配置范围类型（sys_config.scope_type）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
public final class ConfigScopeType {

    /** 平台级：所有城市默认值，兜底 */
    public static final String GLOBAL = "GLOBAL";
    /** 城市级：单城市覆盖 */
    public static final String CITY = "CITY";
    /** 对象级：单服务/单活动覆盖 */
    public static final String OBJECT = "OBJECT";
    /** 渠道级：支付/短信等外部通道参数 */
    public static final String CHANNEL = "CHANNEL";

    private ConfigScopeType() {
    }
}
