package com.itxinfei.housekeeping.trade.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 结算单人工调整请求（S4-A4，运营侧）。
 *
 * <p>必填原因；调整额可为负；生成 {@code item_type=4 人工调整} 明细并回写结算单净额。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单人工调整请求")
public class SettlementAdjustReqDTO {

    /**
     * 调整金额（可为负，向下取整到分）
     */
    @Schema(description = "调整金额（可为负）")
    private BigDecimal adjustAmount;

    /**
     * 调整原因（必填）
     */
    @Schema(description = "调整原因")
    private String reason;

    /**
     * 关联明细 id（可空，定位争议明细）
     */
    @Schema(description = "关联明细 id")
    private List<Long> itemIds;
}
