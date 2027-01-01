package com.itxinfei.housekeeping.trade.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 结算单列表/详情响应（S4-A4）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单响应")
public class SettlementResDTO {

    @Schema(description = "结算单 id")
    private Long id;

    @Schema(description = "结算单号")
    private String settlementNo;

    @Schema(description = "结算主体 id")
    private Long subjectId;

    @Schema(description = "主体类型：2 个体 / 3 机构")
    private Integer subjectType;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "周期开始日期")
    private LocalDate periodStart;

    @Schema(description = "周期结束日期")
    private LocalDate periodEnd;

    @Schema(description = "计入结算的订单数")
    private Integer orderCount;

    @Schema(description = "佣金基数合计（原价小计）")
    private BigDecimal grossAmount;

    @Schema(description = "佣金合计")
    private BigDecimal commissionAmount;

    @Schema(description = "退款扣回合计（正数表示扣）")
    private BigDecimal refundAmount;

    @Schema(description = "违规罚金")
    private BigDecimal penaltyAmount;

    @Schema(description = "人工调整（可为负）")
    private BigDecimal adjustAmount;

    @Schema(description = "应结金额")
    private BigDecimal netAmount;

    @Schema(description = "平台承担优惠额")
    private BigDecimal platformSubsidy;

    @Schema(description = "机构承担券分摊额")
    private BigDecimal couponShare;

    @Schema(description = "结转下期负项（负值）")
    private BigDecimal carryForward;

    @Schema(description = "状态：1 待生成 2 待确认 3 已确认 4 已打款 5 已归档 6 有异议")
    private Integer status;

    @Schema(description = "确认时间")
    private LocalDateTime confirmAt;

    @Schema(description = "确认人")
    private String confirmBy;

    @Schema(description = "打款时间")
    private LocalDateTime payAt;

    @Schema(description = "线下付款凭证号")
    private String payVoucher;

    @Schema(description = "打款操作人")
    private String payOperator;

    @Schema(description = "异议原因")
    private String disputeReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
