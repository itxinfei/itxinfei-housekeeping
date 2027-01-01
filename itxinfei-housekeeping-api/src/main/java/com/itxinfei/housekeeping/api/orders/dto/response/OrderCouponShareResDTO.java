package com.itxinfei.housekeeping.api.orders.dto.response;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单券分摊快照（支付时固化，供结算读取）
 *
 * <p>来源：orders 状态机快照（biz_snapshot.biz_data → OrderSnapshotDTO），
 * 结算侧只读本对象、绝不读当前配置（20-Sprint4 §4.3 红线1）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
public class OrderCouponShareResDTO {

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 券实际抵扣额（市场域 used_amount，权威值；无券/未核销为 null）
     */
    private BigDecimal couponPaid;

    /**
     * 券发行方：1平台、2机构（缺失=1，由写入侧告警）
     */
    private Integer couponIssuer;

    /**
     * 支付/分配时点固化的机构分摊比例（小数）
     */
    private BigDecimal couponShareRate;
}
