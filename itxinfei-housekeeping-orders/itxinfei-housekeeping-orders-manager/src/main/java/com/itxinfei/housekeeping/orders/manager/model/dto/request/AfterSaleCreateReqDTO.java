package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 客户创建售后工单
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "创建售后工单")
public class AfterSaleCreateReqDTO {

    @Schema(description = "订单id")
    @NotNull(message = "订单id不能为空")
    private Long ordersId;

    @Schema(description = "类型，1物品损坏 2服务加项争议 3质量投诉 4超时 5爽约 6其他")
    @NotNull(message = "请选择售后类型")
    private Integer type;

    @Schema(description = "问题描述")
    @NotBlank(message = "请填写问题描述")
    @Size(max = 1000, message = "问题描述不超过1000字")
    private String content;

    @Schema(description = "凭证图，最多6张")
    @Size(max = 6, message = "凭证图最多6张")
    private List<String> imageUrls;

    @Schema(description = "期望处理，1重做 2退款 3补偿 4仅反馈")
    private Integer expectType;
}
