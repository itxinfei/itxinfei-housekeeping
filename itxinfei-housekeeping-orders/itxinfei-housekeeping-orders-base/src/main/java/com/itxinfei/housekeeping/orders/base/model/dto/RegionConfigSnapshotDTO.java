package com.itxinfei.housekeeping.orders.base.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 区域调度配置快照（GAP-DISP-001，决策 3）
 * <p>
 * 支付成功时把 config_region 全部参数与 serve.price 快照进 biz_snapshot，
 * 派单、退款、评价只读快照，不实时读配置——同一订单结果可复现，不受配置变更影响。
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegionConfigSnapshotDTO {

    /** 城市编码 */
    private String cityCode;

    /** （个体）接单量限制 */
    private Integer staffReceiveOrderMax;

    /** （企业）接单量限制 */
    private Integer institutionReceiveOrderMax;

    /** （个体）服务范围半径 km */
    private Integer staffServeRadius;

    /** （企业）服务范围半径 km */
    private Integer institutionServeRadius;

    /** 分流间隔（分钟） */
    private Integer diversionInterval;

    /** 抢单超时时间（分钟） */
    private Integer seizeTimeoutInterval;

    /** 派单策略，1距离 2评分 3接单量 */
    private Integer dispatchStrategy;

    /** 派单每轮间隔（秒，统一单位） */
    private Integer dispatchRoundIntervalSeconds;

    /** 服务id */
    private Long serveId;

    /** 支付时服务单价快照 */
    private BigDecimal servePrice;
}
