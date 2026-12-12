package com.itxinfei.housekeeping.market.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.io.Serializable;

import java.math.BigDecimal;

import java.time.LocalDateTime;



@Data

@Schema(description = "抢券列表信息")

public class SeizeCouponInfoResDTO implements Serializable {

    @Schema(description = "活动id")

    private Long id;

    @Schema(description = "活动名称")

    private String name;

    @Schema(description = "优惠券类型，1：满减，2：折扣")

    private Integer type;

    @Schema(description = "满减限额，0：表示无门槛，其他值：最低消费金额")

    private BigDecimal amountCondition;

    @Schema(description = "折扣率，折扣类型的折扣率，例如：8,打8折")

    private Integer discountRate;

    @Schema(description = "优惠金额，满减或无门槛的优惠金额")

    private BigDecimal discountAmount;

    @Schema(description = "发放开始时间")

    private LocalDateTime distributeStartTime;

    @Schema(description = "发放结束时间")

    private LocalDateTime distributeEndTime;

    @Schema(description = "优惠券配置状态，1：待生效，2：进行中，3：已失效")

    private Integer status;

    @Schema(description = "优惠券剩余数量")

    private Integer remainNum;

    @Schema(description = "发放数量")

    private Integer totalNum;

    @Schema(description = "库存数量")

    private Integer stockNum;

}

