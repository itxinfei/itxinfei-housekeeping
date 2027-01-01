package com.itxinfei.housekeeping.trade.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务方回调重试任务。
 * <p>
 * 渠道回调只负责把钱收到；业务项目（尤其是不在 MQ 体系内的 itxinfei-eldercare/itxinfei-social 等独立部署项目）
 * 通过 HTTP 回调获知支付结果，失败后按指数退避重试，最多 6 次。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("pay_notify_task")
public class PayNotifyTask implements Serializable {
    private static final long serialVersionUID = 2026113000000000002L;

    /** 状态：待发送 */
    public static final int STATUS_PENDING = 0;
    /** 状态：已成功 */
    public static final int STATUS_SUCCESS = 1;
    /** 状态：失败待重试 */
    public static final int STATUS_RETRY = 2;
    /** 状态：已放弃 */
    public static final int STATUS_GIVE_UP = 3;

    /** 最大重试次数 */
    public static final int MAX_RETRY = 6;

    private Long id;

    /**
     * 支付应用ID
     */
    private Long payAppId;

    /**
     * 应用标识（冗余，便于定位）
     */
    private String appKey;

    /**
     * 交易单号
     */
    private Long tradingOrderNo;

    /**
     * 业务订单号
     */
    private Long productOrderNo;

    /**
     * PAY-支付成功，REFUND-退款成功
     */
    private String notifyType;

    /**
     * 目标地址
     */
    private String notifyUrl;

    /**
     * 回调报文（JSON）
     */
    private String payload;

    /**
     * 0-待发送，1-成功，2-失败待重试，3-已放弃
     */
    private Integer status;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    /**
     * 下次重试时间
     */
    private LocalDateTime nextRetryTime;

    private String lastError;

    @TableField("created")
    private LocalDateTime created;

    @TableField("updated")
    private LocalDateTime updated;
}
