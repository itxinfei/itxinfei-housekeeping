package com.itxinfei.housekeeping.trade.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单明细响应（S4-A4，逐单可展开）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单明细响应")
public class SettlementItemResDTO {

    @Schema(description = "明细 id")
    private Long id;

    @Schema(description = "所属结算单 id")
    private Long settlementId;

    @Schema(description = "业务订单 id")
    private Long orderId;

    @Schema(description = "服务单 id")
    private Long serveId;

    @Schema(description = "明细类型：1 订单收入 2 退款扣回 3 罚金 4 人工调整 5 平台补贴 6 券分摊")
    private Integer itemType;

    @Schema(description = "原价小计（佣金基数）")
    private BigDecimal gross;

    @Schema(description = "佣金率（小数，4 位）")
    private BigDecimal commissionRate;

    @Schema(description = "佣金")
    private BigDecimal commission;

    @Schema(description = "本明细净额")
    private BigDecimal net;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
