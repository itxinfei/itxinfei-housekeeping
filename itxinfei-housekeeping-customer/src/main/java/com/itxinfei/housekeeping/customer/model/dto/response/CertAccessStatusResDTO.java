package com.itxinfei.housekeeping.customer.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 准入状态总览（S4-B3）：哪项材料缺/过期/驳回、哪项考试未通过/未配置。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "准入状态总览")
public class CertAccessStatusResDTO {

    @Schema(description = "是否可抢单（材料+考试综合）")
    private Boolean canSeize;

    @Schema(description = "阻断/待补项原因列表")
    private List<String> missingReasons;

    @Schema(description = "材料项状态")
    private List<ProviderCertMaterialResDTO> materials;

    @Schema(description = "考试项状态")
    private List<CertExamResDTO> exams;

    /**
     * 材料项简况。
     */
    @Data
    @Schema(description = "材料项简况")
    public static class ProviderCertMaterialResDTO {

        @Schema(description = "材料类型：1身份证 2健康证 3无犯罪承诺 4技能证书 5培训/考试合格")
        private Integer certType;

        @Schema(description = "审核状态：0待审 1通过 2驳回")
        private Integer verifyStatus;

        @Schema(description = "失效日期")
        private String expireAt;

        @Schema(description = "驳回/缺失原因")
        private String reason;
    }
}
