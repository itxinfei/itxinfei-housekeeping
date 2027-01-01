package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 运营回复/索要材料
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "工单回复")
public class AfterSaleReplyReqDTO {

    @Schema(description = "回复内容")
    @NotBlank(message = "请填写回复内容")
    @Size(max = 1000, message = "回复内容不超过1000字")
    private String note;

    @Schema(description = "是否转待客户补充，true 则状态置 2")
    private Boolean needSupplement;
}
