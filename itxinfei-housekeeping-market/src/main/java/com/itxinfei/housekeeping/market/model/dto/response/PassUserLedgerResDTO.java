package com.itxinfei.housekeeping.market.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 次卡持有台账行（S3-A5）：某用户包 + 额度使用概况
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
@Schema(description = "次卡持有台账行")
public class PassUserLedgerResDTO {

    @Schema(description = "用户次卡id")
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "模板名称快照")
    private String templateName;

    @Schema(description = "总次数")
    private Integer totalCount;

    @Schema(description = "剩余次数")
    private Integer remainCount;

    @Schema(description = "已用次数（= 总次数 - 剩余次数）")
    private Integer usedCount;

    @Schema(description = "折扣率快照，0.90 = 九折")
    private BigDecimal discountRate;

    @Schema(description = "免上门费（1：免，0：不免）")
    private Integer freeVisitFee;

    @Schema(description = "到期时间")
    private LocalDateTime expireTime;

    @Schema(description = "状态，0：可用，1：已用完，2：已过期，3：已作废")
    private Integer status;

    @Schema(description = "创建时间（发放时间）")
    private LocalDateTime createTime;

    @Schema(description = "是否异常：已回退/未回退核销条数与额度不一致时为 true")
    private Boolean abnormal;

}
