package com.itxinfei.housekeeping.market.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端券回退流水分页查询入参（OP-CPN-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端券回退流水分页查询入参")
public class CouponUseBackPageQueryReqDTO extends PageQueryDTO {

    @Schema(description = "优惠券id")
    private Long couponId;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "订单id")
    private String ordersId;

    @Schema(description = "回退时间起（含），yyyy-MM-dd HH:mm:ss")
    private String minUseBackTime;

    @Schema(description = "回退时间止（不含），yyyy-MM-dd HH:mm:ss")
    private String maxUseBackTime;
}
