package com.itxinfei.housekeeping.market.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 次卡持有台账分页查询（S3-A5）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Data
@Schema(description = "次卡持有台账分页查询模型")
public class PassUserPageQueryReqDTO extends PageQueryDTO {

    @Schema(description = "用户id，不传查全部")
    private Long userId;

    @Schema(description = "模板id，不传查全部")
    private Long templateId;

    @Schema(description = "状态，0：可用，1：已用完，2：已过期，3：已作废；不传查全部")
    private Integer status;

}
