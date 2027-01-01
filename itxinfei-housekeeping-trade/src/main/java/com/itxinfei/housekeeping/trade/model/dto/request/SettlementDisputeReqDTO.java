package com.itxinfei.housekeeping.trade.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 结算单异议请求（S4-A4，机构/个体侧）。
 *
 * <p>必填异议原因，且至少指定一条争议明细；提交后状态置为「有异议」。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单异议请求")
public class SettlementDisputeReqDTO {

    /**
     * 异议原因（必填）
     */
    @Schema(description = "异议原因")
    private String reason;

    /**
     * 争议明细 id（至少一条）
     */
    @Schema(description = "争议明细 id")
    private List<Long> itemIds;
}
