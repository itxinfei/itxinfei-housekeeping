package com.itxinfei.housekeeping.market.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



@Data

@Schema(description = "活动分页字段模型")

public class ActivityInfoResDTO {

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

    @Schema(description = "发放数量，0：表示无限量，其他正数表示最大发放量")

    private Integer totalNum;

    @Schema(description = "领取数量")

    private Integer receiveNum;

    @Schema(description = "核销数量")

    private Integer writeOffNum;

    @Schema(description = "有效期天数")

    private Integer validityDays;

    @Schema(description = "创建时间")

    private LocalDateTime createTime;

    @Schema(description = "更新时间")

    private LocalDateTime updateTime;

    @Schema(description = "适用城市编码列表，空=全城通用")

    private java.util.List<String> cityCodes;

    @Schema(description = "适用服务项id列表，空=全服务项通用")

    private java.util.List<Long> serveItemIds;

}

