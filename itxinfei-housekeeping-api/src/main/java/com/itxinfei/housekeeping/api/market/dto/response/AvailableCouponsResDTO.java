package com.itxinfei.housekeeping.api.market.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



@Data

@Schema(description = "优惠券信息")

public class AvailableCouponsResDTO {

    @Schema(description = "优惠券id")

    private Long id;



    /**

     * 优惠券名称

     */

    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 活动id

     */

    @Schema(description = "活动id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long activityId;



    @Schema(description = "使用类型，1：满减，2：折扣", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer type;



    /**

     * 折扣

     */

    @Schema(description = "折扣")

    private Integer discountRate;



    /**

     * 优惠金额

     */

    @Schema(description = "优惠金额")

    private BigDecimal discountAmount;



    /**

     * 满减金额

     */

    @Schema(description = "满减条件,0:表示无门槛", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal amountCondition;



    /**

     * 有效期

     */

    @Schema(description = "优惠券过期时间")

    private LocalDateTime validityTime;

}

