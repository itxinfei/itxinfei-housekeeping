package com.itxinfei.housekeeping.orders.history.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 运营端订单多维统计分组查询（OP-DASH-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "订单多维统计分组查询模型")
public class OrderStatisticsGroupReqDTO {

    @Schema(description = "统计时间下限（含）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime minTime;

    @Schema(description = "统计时间上限（含）")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime maxTime;

    @Schema(description = "城市编码，可选")
    private String cityCode;

    @Schema(description = "服务类型id，可选")
    private Long serveTypeId;

    @Schema(description = "服务项id，可选")
    private Long serveItemId;

    @Schema(description = "分组维度：date 按日 / city 按城市 / serveType 按服务类型 / serveItem 按服务项，默认 date")
    private String groupBy;
}
