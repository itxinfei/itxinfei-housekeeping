package com.itxinfei.housekeeping.api.market.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 券分摊快照信息（供订单服务支付成功时固化，内部接口使用）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-25
 */
@Data
@Schema(description = "券分摊快照信息")
public class CouponShareSnapshotDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "优惠券id")
    private Long couponId;

    @Schema(description = "活动id")
    private Long activityId;

    @Schema(description = "券发行方：1平台、2机构")
    private Integer issuerType;

    @Schema(description = "发行机构id（issuerType=2 时必填，平台券为null）")
    private Long issuerId;

    @Schema(description = "本券实际抵扣额（核销时写入）")
    private BigDecimal usedAmount;

    @Schema(description = "优惠券状态：1未使用 2已使用 3已过期")
    private Integer status;
}
