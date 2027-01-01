package com.itxinfei.housekeeping.foundations.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 区域服务批量上下架结果（OP-SRV-008）：成功数 + 失败明细。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "区域服务批量上下架结果")
public class ServeBatchSaleResultResDTO {

    @Schema(description = "成功数量")
    private Integer successCount = 0;

    @Schema(description = "失败明细")
    private List<FailItem> failList = new ArrayList<>();

    @Data
    @Schema(description = "操作失败条目")
    public static class FailItem {

        @Schema(description = "服务id")
        private Long id;

        @Schema(description = "失败原因")
        private String reason;
    }
}
