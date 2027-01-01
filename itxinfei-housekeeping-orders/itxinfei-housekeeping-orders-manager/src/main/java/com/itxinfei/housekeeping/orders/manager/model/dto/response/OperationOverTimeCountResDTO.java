package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营看板 - 超时订单计数。
 *
 * <p>口径（规格 OP-DASH-001）：超时订单 = 派单超时 + 服务超时。
 * 服务阶段迟到仅作看板提醒，不自动取消/记违约（见 06 规格自动动作边界）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "运营看板超时订单计数")
public class OperationOverTimeCountResDTO {

    @Schema(description = "派单超时订单数（派单中且已过预约时间）")
    private Long dispatchOverTimeCount;

    @Schema(description = "服务超时服务单数（已开始且实际开始晚于预约 30 分钟）")
    private Long serveOverTimeCount;

    @Schema(description = "超时订单合计")
    private Long total;

    public static OperationOverTimeCountResDTO empty() {
        return new OperationOverTimeCountResDTO(0L, 0L, 0L);
    }
}
