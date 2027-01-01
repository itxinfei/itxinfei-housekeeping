package com.itxinfei.housekeeping.market.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运营端券回退流水条目（OP-CPN-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端券回退流水条目")
public class CouponUseBackResDTO {

    @Schema(description = "回退记录id")
    private Long id;

    @Schema(description = "优惠券id")
    private Long couponId;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "订单id")
    private String ordersId;

    @Schema(description = "活动id")
    private Long activityId;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠金额/折扣额")
    private BigDecimal discountAmount;

    @Schema(description = "核销时间")
    private LocalDateTime writeOffTime;

    @Schema(description = "回退时间")
    private LocalDateTime useBackTime;
}
