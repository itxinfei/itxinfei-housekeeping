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
 * 已结算退款待扣回登记表（Sprint4 S4-A5，GAP-SET-001）。
 *
 * <p>口径：订单已进入结算单（状态 3/4/5）后发生退款，不回头改原单，先登记在此，
 * 由下期结算聚合成 {@code item_type=2 退款扣回} 明细；扣回额取该单已结算的 `net`（服务者实得部分），
 * 不是用户退款额。未出单的退款直接从 gross 排除，不进本表。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("settlement_refund_hold")
public class SettlementRefundHold implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 业务订单 id
     */
    private Long orderId;

    /**
     * 服务单 id（可空）
     */
    private Long serveId;

    /**
     * 结算主体 id
     */
    private Long subjectId;

    /**
     * 主体类型：2 个体 / 3 机构
     */
    private Integer subjectType;

    /**
     * 城市编码
     */
    private String cityCode;

    /**
     * 扣回金额（正数表示扣，取自原结算明细 net）
     */
    private BigDecimal deductAmount;

    /**
     * 关联原结算单 id（可空，定位历史结算用）
     */
    private Long sourceSettlementId;

    /**
     * 处理状态：0 待扣回 1 已入下期结算单
     */
    private Integer status;

    /**
     * 退款单号（幂等追溯）
     */
    private Long refundNo;

    /**
     * 备注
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
