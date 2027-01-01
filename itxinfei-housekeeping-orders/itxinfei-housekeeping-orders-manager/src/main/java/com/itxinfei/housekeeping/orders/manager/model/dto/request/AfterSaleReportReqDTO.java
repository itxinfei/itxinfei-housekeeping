package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 服务者现场异常上报（复用售后工单，来源=服务者）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "服务者现场异常上报")
public class AfterSaleReportReqDTO {

    @Schema(description = "服务单id")
    @NotNull(message = "服务单id不能为空")
    private Long ordersServeId;

    @Schema(description = "类型，1物品损坏 2服务加项争议 3质量投诉 4超时 5爽约 6其他")
    @NotNull(message = "请选择异常类型")
    private Integer type;

    @Schema(description = "现场说明")
    @NotBlank(message = "请填写现场说明")
    @Size(max = 1000, message = "说明不超过1000字")
    private String content;

    @Schema(description = "凭证图，最多6张")
    @Size(max = 6, message = "凭证图最多6张")
    private List<String> imageUrls;
}
