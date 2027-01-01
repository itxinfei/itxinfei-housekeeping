package com.itxinfei.housekeeping.trade.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单打款登记请求（S4-A4，运营侧）。
 *
 * <p>必填凭证号、打款时间、操作人；打款金额必须等于应结净额，差 1 分拒绝；
 * 同一凭证号不允许重复核销多单。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单打款登记请求")
public class SettlementPayReqDTO {

    /**
     * 线下付款凭证号（必填，不可重复）
     */
    @Schema(description = "线下付款凭证号")
    private String payVoucher;

    /**
     * 打款时间（必填）
     */
    @Schema(description = "打款时间")
    private LocalDateTime payAt;

    /**
     * 打款操作人（必填）
     */
    @Schema(description = "打款操作人")
    private String payOperator;

    /**
     * 本次打款金额（必须等于结算单 net_amount）
     */
    @Schema(description = "本次打款金额")
    private BigDecimal payAmount;
}
