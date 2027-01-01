package com.itxinfei.housekeeping.api.market.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户次卡响应（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "用户次卡")
public class PassUserResDTO {

    @Schema(description = "次卡id")
    private Long id;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "总次数")
    private Integer totalCount;

    @Schema(description = "剩余次数")
    private Integer remainCount;

    @Schema(description = "折扣率")
    private BigDecimal discountRate;

    @Schema(description = "是否免上门费，1：是")
    private Integer freeVisitFee;

    @Schema(description = "到期时间")
    private LocalDateTime expireTime;
}
