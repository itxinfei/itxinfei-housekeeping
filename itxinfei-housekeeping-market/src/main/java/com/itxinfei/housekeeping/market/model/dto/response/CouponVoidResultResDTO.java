package com.itxinfei.housekeeping.market.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 运营端券作废结果（OP-CPN-003）：成功数 + 失败明细。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端券作废结果")
public class CouponVoidResultResDTO {

    @Schema(description = "成功作废数量")
    private Integer successCount = 0;

    @Schema(description = "失败明细")
    private List<FailItem> failList = new ArrayList<>();

    @Data
    @Schema(description = "作废失败条目")
    public static class FailItem {

        @Schema(description = "券id")
        private Long id;

        @Schema(description = "失败原因")
        private String reason;
    }
}
