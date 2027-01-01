package com.itxinfei.housekeeping.trade.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单明细（Sprint4 S4-A1，GAP-SET-001）
 *
 * <p>对账唯一依据：结算单汇总金额必须能由本表按 item_type 求和复算，误差 0；
 * 对不上则拒绝生成结算单并告警，不允许先出单再手工调平。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("settlement_item")
public class SettlementItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属结算单 id
     */
    private Long settlementId;

    /**
     * 业务订单 id
     */
    private Long orderId;

    /**
     * 服务单 id（可空）
     */
    private Long serveId;

    /**
     * 明细类型：1 订单收入 2 退款扣回 3 罚金 4 人工调整 5 平台补贴 6 券分摊（见 SettlementItemTypeEnum）
     */
    private Integer itemType;

    /**
     * 原价小计（佣金基数）
     */
    private BigDecimal gross;

    /**
     * 佣金率（小数，4 位）
     */
    private BigDecimal commissionRate;

    /**
     * 佣金
     */
    private BigDecimal commission;

    /**
     * 本明细净额
     */
    private BigDecimal net;

    /**
     * 平台补贴金额（item_type=5 专用；该类型行 gross/commission/net 恒为 0）
     */
    private BigDecimal subsidyAmount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 扣回来源：退款扣回明细记录被扣回的原订单 id，用于幂等防重复入账；收入/调整等明细为空
     */
    private Long refundSourceOrderId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
