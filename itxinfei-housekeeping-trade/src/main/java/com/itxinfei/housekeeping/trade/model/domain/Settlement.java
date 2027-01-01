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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 结算单（Sprint4 S4-A1，GAP-SET-001）
 *
 * <p>口径：做账不做钱——本期不做自动代付，线下转账后回填凭证。
 * 汇总金额必须可由 {@link SettlementItem} 按 item_type 求和复算，误差 0。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("settlement")
public class Settlement implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 结算单号：JS{subjectType}{subjectId 后6位}{periodStart yyyyMMdd}
     */
    private String settlementNo;

    /**
     * 结算主体 id（服务者或机构 id）
     */
    private Long subjectId;

    /**
     * 主体类型：2 个体 / 3 机构（UserType）
     */
    private Integer subjectType;

    /**
     * 城市编码
     */
    private String cityCode;

    /**
     * 周期开始日期
     */
    private LocalDate periodStart;

    /**
     * 周期结束日期
     */
    private LocalDate periodEnd;

    /**
     * 计入结算的订单数
     */
    private Integer orderCount;

    /**
     * 折后小计合计（佣金基数，按原价构成）
     */
    private BigDecimal grossAmount;

    /**
     * 佣金合计
     */
    private BigDecimal commissionAmount;

    /**
     * 本期扣回的退款（正数表示扣）
     */
    private BigDecimal refundAmount;

    /**
     * 违规罚金
     */
    private BigDecimal penaltyAmount;

    /**
     * 人工调整（需原因，可为负）
     */
    private BigDecimal adjustAmount;

    /**
     * 应结金额
     */
    private BigDecimal netAmount;

    /**
     * 平台承担的优惠额（券 + 权益 + 免上门费中平台承担部分）
     */
    private BigDecimal platformSubsidy;

    /**
     * 本单机构承担的券分摊额合计
     */
    private BigDecimal couponShare;

    /**
     * 结转下期的负项（负值）
     */
    private BigDecimal carryForward;

    /**
     * 状态：1 待生成 2 待确认 3 已确认 4 已打款 5 已归档 6 有异议（见 SettlementStatusEnum）
     */
    private Integer status;

    /**
     * 确认时间
     */
    private LocalDateTime confirmAt;

    /**
     * 确认人
     */
    private String confirmBy;

    /**
     * 打款时间
     */
    private LocalDateTime payAt;

    /**
     * 线下付款凭证号
     */
    private String payVoucher;

    /**
     * 打款操作人
     */
    private String payOperator;

    /**
     * 异议原因
     */
    private String disputeReason;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
