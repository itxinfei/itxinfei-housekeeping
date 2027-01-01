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
 * 对账差异表（GAP-PAY-003：日终对账落差异报表，供运营核查与导出）
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("reconciliation_diff")
public class ReconciliationDiff implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 对账日期（T-1，yyyy-MM-dd）
     */
    private String reconcileDate;

    /**
     * 对账业务类型：TRADE 付款单 / REFUND 退款单
     */
    private String bizType;

    /**
     * 交易系统订单号
     */
    private Long tradingOrderNo;

    /**
     * 本次退款订单号（退款单差异时填写）
     */
    private Long refundNo;

    /**
     * 业务系统订单号
     */
    private Long productOrderNo;

    /**
     * 业务系统应用标识
     */
    private String productAppId;

    /**
     * 支付/退款渠道
     */
    private String tradingChannel;

    /**
     * 差异类型：
     * LOCAL_ONLY 本地有渠道无（可能未真正支付/退款）；
     * CHANNEL_ONLY 渠道有本地无（回调丢失）；
     * AMOUNT_MISMATCH 金额不符；
     * STATE_MISMATCH 状态不符；
     * STUCK 本地僵死（长时间停留在中间态）
     */
    private String diffType;

    /**
     * 本地记录的状态码
     */
    private String localState;

    /**
     * 渠道侧最新状态码（渠道不可用/查询失败时为空）
     */
    private String channelState;

    /**
     * 本地金额（元）
     */
    private BigDecimal localAmount;

    /**
     * 渠道侧金额（元，查询失败时为空）
     */
    private BigDecimal channelAmount;

    /**
     * 第三方交易号/退款单号
     */
    private String thirdOrderId;

    /**
     * 处理状态：OPEN 待处理 / RESOLVED 已处理 / IGNORED 忽略
     */
    private String handleStatus;

    /**
     * 差异描述与复核说明
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
