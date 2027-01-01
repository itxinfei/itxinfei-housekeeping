package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营看板首页汇总（规格 OP-DASH-001）。
 *
 * <p>本地可算指标（今日订单量/成交额/待接单/退款失败/活跃服务者/超时）在 orders-manager 落库计数；
 * 跨域指标（待审核认证/差评待处理）由 customer 内部接口返回，远程失败时兜底为 0，不阻断看板。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营看板首页汇总")
public class OperationDashboardSummaryResDTO {

    @Schema(description = "今日订单量（今日 00:00 起创建，含取消）")
    private Long todayOrderCount;

    @Schema(description = "今日成交额（今日支付成功订单实付合计）")
    private BigDecimal todayGmv;

    @Schema(description = "待接单订单（派单中且距预约不足 2 小时）")
    private Long pendingAcceptCount;

    @Schema(description = "超时订单计数（派单超时 + 服务超时，仅提醒）")
    private OperationOverTimeCountResDTO overTimeCount;

    @Schema(description = "待审核认证数量（customer 域）")
    private Long pendingCertCount;

    @Schema(description = "退款失败订单数量")
    private Long refundFailCount;

    @Schema(description = "活跃服务者数量（今日有接单或完成行为，按服务者去重）")
    private Long activeProviderCount;

    @Schema(description = "差评待处理数量（customer 域）")
    private Long badReviewPendingCount;
}
