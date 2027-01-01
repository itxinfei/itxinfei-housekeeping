package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 运营人工指派服务者/机构入参
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "人工指派服务者入参")
public class OrderAssignReqDTO {

    @Schema(description = "订单id")
    @NotNull(message = "订单id不能为空")
    private Long ordersId;

    @Schema(description = "服务人员或机构id")
    @NotNull(message = "被指派服务者不能为空")
    private Long serveProviderId;

    @Schema(description = "服务人员或机构类型，2：服务人员，3：机构")
    @NotNull(message = "服务者类型不能为空")
    private Integer serveProviderType;

    @Schema(description = "指派备注（可选）")
    private String remark;
}
