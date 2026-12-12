package com.itxinfei.housekeeping.market.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "活动分页查询模型")

public class ActivityQueryForPageReqDTO extends PageQueryDTO {

    @Schema(description = "活动id")

    private Long id;

    @Schema(description = "活动名称")

    private String name;

    @Schema(description = "类型，，1：满减，2：折扣")

    private Integer type;

    @Schema(description = "优惠券配置状态，1：待生效，2：进行中，3：已失效")

    private Integer status;

}

