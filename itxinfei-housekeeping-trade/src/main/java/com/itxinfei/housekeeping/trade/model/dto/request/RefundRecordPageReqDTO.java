package com.itxinfei.housekeeping.trade.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端退款记录分页查询入参（OP-REF-001）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端退款记录分页查询入参")
public class RefundRecordPageReqDTO extends PageQueryDTO {

    @Schema(description = "交易系统订单号")
    private Long tradingOrderNo;

    @Schema(description = "业务系统订单号")
    private Long productOrderNo;

    @Schema(description = "本次退款订单号")
    private Long refundNo;

    @Schema(description = "退款状态：0 发起退款，1 退款中，2 成功，3 失败")
    private Integer refundStatus;

    @Schema(description = "退款时间起（含），yyyy-MM-dd HH:mm:ss")
    private String minTime;

    @Schema(description = "退款时间止（不含），yyyy-MM-dd HH:mm:ss")
    private String maxTime;
}
