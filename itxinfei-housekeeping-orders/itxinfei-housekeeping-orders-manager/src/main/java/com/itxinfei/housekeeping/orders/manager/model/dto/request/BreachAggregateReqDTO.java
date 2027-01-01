package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端违约聚合查询入参（OP-BRK-001）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端违约聚合查询入参")
public class BreachAggregateReqDTO {

    @Schema(description = "服务人员/机构id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;
}
