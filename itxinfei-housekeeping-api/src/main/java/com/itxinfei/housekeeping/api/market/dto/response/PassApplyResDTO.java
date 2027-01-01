package com.itxinfei.housekeeping.api.market.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <p>
 * 次卡下单核销结果（07 方案：折扣与免上门费拆分，供结算 item_type=5 取数）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
@Accessors(chain = true)
@Schema(description = "次卡核销结果")
public class PassApplyResDTO {

    @Schema(description = "抵扣金额（次卡折扣部分，平台承担）")
    private BigDecimal discountAmount;

    @Schema(description = "本次免掉的上门费（平台承担；0 表示未免）")
    private BigDecimal freeVisitFeeAmount;

    @Schema(description = "阶梯折扣率快照（S3-A2；1.0000=无）")
    private BigDecimal tierRate;

    @Schema(description = "权益包折扣率快照（S3-A2）")
    private BigDecimal passRate;

    @Schema(description = "实际生效折扣率 = min(阶梯, 权益包)（S3-A2）")
    private BigDecimal appliedRate;

    @Schema(description = "折后服务费（对账复算用）")
    private BigDecimal serviceFeeAfter;
}
