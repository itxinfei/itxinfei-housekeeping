package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端违约聚合条目（OP-BRK-001）：按服务者汇总累计与近 30 天违约次数。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端违约聚合条目")
public class BreachAggregateResDTO {

    @Schema(description = "服务人员/机构id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;

    @Schema(description = "累计违约次数")
    private Integer totalCount;

    @Schema(description = "近 30 天违约次数")
    private Integer recent30Count;
}
