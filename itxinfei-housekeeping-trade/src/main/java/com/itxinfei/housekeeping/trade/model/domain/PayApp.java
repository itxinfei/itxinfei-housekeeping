package com.itxinfei.housekeeping.trade.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 支付应用：一个业务项目（itxinfei-housekeeping/itxinfei-eldercare/itxinfei-social/itxinfei-takeout/itxinfei-finance）注册一个应用，
 * 一个应用下可以挂多个通道（支付宝、微信、MOCK、OFFLINE）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("pay_app")
public class PayApp implements Serializable {
    private static final long serialVersionUID = 2026113000000000001L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 应用标识，如 itxinfei-eldercare.app
     */
    private String appKey;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 租户ID，0 表示平台自营
     */
    private Long tenantId;

    /**
     * 业务方支付结果回调地址
     */
    private String notifyUrl;

    /**
     * 1-启用，0-停用
     */
    private Integer status;

    /**
     * 备注
     */
    private String memo;

    @TableField("created")
    private LocalDateTime created;

    @TableField("updated")
    private LocalDateTime updated;
}
