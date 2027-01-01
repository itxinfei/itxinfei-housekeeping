package com.itxinfei.housekeeping.orders.history.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营端订单多维统计分组结果（OP-DASH-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "订单多维统计分组结果")
public class OrderStatisticsGroupResDTO {

    @Schema(description = "分组键（日期串/城市编码/服务类型id/服务项id）")
    private String dimensionKey;

    @Schema(description = "分组名称")
    private String dimensionName;

    @Schema(description = "下单量（笔）")
    private Integer totalOrderNum;

    @Schema(description = "支付量（笔）")
    private Integer payOrderNum;

    @Schema(description = "完成量（笔）")
    private Integer finishOrderNum;

    @Schema(description = "取消量（笔）")
    private Integer cancelOrderNum;

    @Schema(description = "退单率（%，取消量/支付量，保留 2 位）")
    private BigDecimal refundRate;

    @Schema(description = "GMV（元，已支付未退款实付合计）")
    private BigDecimal gmv;

    @Schema(description = "客单价（元/单，GMV/支付量）")
    private BigDecimal avgPrice;

    @Schema(description = "平均接单时长（分钟，派单时间-下单时间）")
    private BigDecimal avgAcceptMinutes;

    @Schema(description = "平均服务时长（分钟，实际结束-实际开始）")
    private BigDecimal avgServeMinutes;
}
