package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 评价追评请求体（CU-EVL-002）：首评后 7 日内可追加 1 次，不改首评星级。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "评价追评请求体")
public class EvaluationAppendReqDTO {

    @Schema(description = "订单id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long ordersId;

    @Schema(description = "追评内容，0–500 字")
    private String appendContent;

    @Schema(description = "追评图片列表，0–6 张")
    private String[] appendPictureArray;
}
