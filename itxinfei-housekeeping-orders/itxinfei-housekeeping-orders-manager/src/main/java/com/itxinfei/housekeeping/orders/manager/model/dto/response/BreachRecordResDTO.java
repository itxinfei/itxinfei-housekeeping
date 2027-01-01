package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 运营端违约记录条目（OP-BRK-001）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端违约记录条目")
public class BreachRecordResDTO {

    @Schema(description = "违约记录id")
    private Long id;

    @Schema(description = "服务人员/机构id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;

    @Schema(description = "违约行为类型：1 待分配取消 / 2 待服务取消 / 3 服务中取消 / 4 拒绝接单")
    private Integer behaviorType;

    @Schema(description = "违约原因")
    private String breachReason;

    @Schema(description = "服务项名称")
    private String serveItemName;

    @Schema(description = "服务地址")
    private String serveAddress;

    @Schema(description = "被服务人id")
    private Long servedUserId;

    @Schema(description = "被服务人手机号（脱敏）")
    private String servedPhone;

    @Schema(description = "违约时间")
    private LocalDateTime breachTime;

    @Schema(description = "违约日期，yyyyMMdd")
    private Integer breachDay;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "服务单id")
    private Long ordersServeId;
}
