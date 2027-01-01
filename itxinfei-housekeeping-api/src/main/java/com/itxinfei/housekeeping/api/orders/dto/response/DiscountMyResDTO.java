package com.itxinfei.housekeeping.api.orders.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 我的阶梯折扣视图（S3-A2）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
@Schema(description = "我的阶梯折扣")
public class DiscountMyResDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "统计窗口内已完成单量（status=500 且无退款）")
    private Long completedOrders;

    @Schema(description = "当前档位：0 无 / 1 / 2 / 3")
    private Integer tier;

    @Schema(description = "当前生效折扣率，如 0.9000")
    private BigDecimal rate;

    @Schema(description = "下一档折扣率；已是最高档或功能关闭时为空")
    private BigDecimal nextTierRate;

    @Schema(description = "升下一档还差的完成单量；无下一档时为空")
    private Long ordersToNextTier;

    @Schema(description = "统计窗口（月）")
    private Integer windowMonths;

    @Schema(description = "阶梯折扣开关是否开启")
    private Boolean enabled;
}
