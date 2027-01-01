package com.itxinfei.housekeeping.foundations.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 区域服务批量上下架入参（OP-SRV-008）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "区域服务批量上下架入参")
public class ServeBatchSaleReqDTO {

    /**
     * 服务id列表，单次最多 100 条
     */
    @NotEmpty(message = "请选择要操作的服务")
    @Size(max = 100, message = "单次最多操作 100 条服务")
    @Schema(description = "服务id列表，单次最多 100 条")
    private List<Long> ids;

    /**
     * 售卖状态：1 下架，2 上架
     */
    @NotNull(message = "操作状态不能为空")
    @Schema(description = "售卖状态：1 下架，2 上架")
    private Integer saleStatus;
}
