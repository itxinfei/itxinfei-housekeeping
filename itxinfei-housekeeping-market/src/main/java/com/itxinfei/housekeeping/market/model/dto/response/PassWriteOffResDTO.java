package com.itxinfei.housekeeping.market.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 次卡核销/回退流水行（S3-A5）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
@Schema(description = "次卡核销/回退流水行")
public class PassWriteOffResDTO {

    @Schema(description = "核销记录id")
    private Long id;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "抵扣金额（次卡折扣部分）")
    private BigDecimal discountAmount;

    @Schema(description = "本次免掉的上门费")
    private BigDecimal freeVisitFeeAmount;

    @Schema(description = "是否已回退，0：未回退，1：已回退")
    private Integer isRollback;

    @Schema(description = "发生时间")
    private LocalDateTime createTime;

}
