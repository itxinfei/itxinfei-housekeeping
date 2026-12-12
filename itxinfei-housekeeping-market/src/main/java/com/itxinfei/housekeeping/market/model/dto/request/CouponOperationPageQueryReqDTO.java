package com.itxinfei.housekeeping.market.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.Null;



@Data

@Schema(description = "运营端优惠券查询模型")

public class CouponOperationPageQueryReqDTO extends PageQueryDTO {

    @Schema(description = "活动id", requiredMode = Schema.RequiredMode.REQUIRED)

    @Null(message = "请先选择活动")

    private Long activityId;

}

