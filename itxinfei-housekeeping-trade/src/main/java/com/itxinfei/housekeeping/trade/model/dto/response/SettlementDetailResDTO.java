package com.itxinfei.housekeeping.trade.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 结算单详情响应（表头 + 明细列表，S4-A4）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "结算单详情响应")
public class SettlementDetailResDTO {

    @Schema(description = "结算单表头")
    private SettlementResDTO settlement;

    @Schema(description = "明细列表")
    private List<SettlementItemResDTO> items;
}
