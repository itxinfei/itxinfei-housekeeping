package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 客户补充材料（仅"待客户补充"状态可用）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "补充售后材料")
public class AfterSaleSupplementReqDTO {

    @Schema(description = "补充说明")
    @NotBlank(message = "请填写补充说明")
    @Size(max = 1000, message = "补充说明不超过1000字")
    private String content;

    @Schema(description = "补充图片，最多6张")
    @Size(max = 6, message = "图片最多6张")
    private List<String> imageUrls;
}
