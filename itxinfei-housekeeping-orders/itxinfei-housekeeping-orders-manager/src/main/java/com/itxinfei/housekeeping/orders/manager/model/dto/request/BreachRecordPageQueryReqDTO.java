package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端违约记录分页查询入参（OP-BRK-001）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端违约记录分页查询入参")
public class BreachRecordPageQueryReqDTO extends PageQueryDTO {

    @Schema(description = "服务人员/机构id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;

    @Schema(description = "违约行为类型：1 待分配取消 / 2 待服务取消 / 3 服务中取消 / 4 拒绝接单")
    private Integer behaviorType;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "违约时间起（含），yyyy-MM-dd HH:mm:ss")
    private String minBreachTime;

    @Schema(description = "违约时间止（不含），yyyy-MM-dd HH:mm:ss")
    private String maxBreachTime;
}
