package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营端服务单监管聚合结果（OP-ORD-006）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "服务单监管聚合结果")
public class ServeMonitorResDTO {

    @Schema(description = "服务人员/机构id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "接单数（服务单总数）")
    private Integer acceptNum;

    @Schema(description = "完成数（服务完成）")
    private Integer finishNum;

    @Schema(description = "取消数")
    private Integer cancelNum;

    @Schema(description = "违约数（关联违约记录）")
    private Integer breachNum;

    @Schema(description = "平均履约及时度（分钟，实际开始-预约时间，近似口径，非真实接单响应时长）")
    private BigDecimal avgAcceptMinutes;

    @Schema(description = "平均服务时长（分钟，实际结束-实际开始）")
    private BigDecimal avgServeMinutes;
}
