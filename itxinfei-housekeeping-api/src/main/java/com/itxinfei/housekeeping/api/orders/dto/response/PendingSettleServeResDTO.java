package com.itxinfei.housekeeping.api.orders.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 待结算服务单（Sprint4 S4-A3，GAP-SET-001）
 *
 * <p>供结算生成 Job 扫描：服务完成、已过售后期、未结算的服务单。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
public class PendingSettleServeResDTO {

    /**
     * 服务单id
     */
    private Long id;

    /**
     * 订单id
     */
    private Long ordersId;

    /**
     * 服务人员/机构id
     */
    private Long serveProviderId;

    /**
     * 服务者类型，2 个体 / 3 机构
     */
    private Integer serveProviderType;

    /**
     * 城市编码
     */
    private String cityCode;

    /**
     * 订单金额（原价小计，佣金基数）
     */
    private BigDecimal ordersAmount;

    /**
     * 实际服务完结时间
     */
    private LocalDateTime realServeEndTime;
}
