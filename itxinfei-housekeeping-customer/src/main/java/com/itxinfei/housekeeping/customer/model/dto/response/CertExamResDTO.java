package com.itxinfei.housekeeping.customer.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 可参加考试项（S4-B3）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "可参加考试项")
public class CertExamResDTO {

    @Schema(description = "考卷id")
    private Long examId;

    @Schema(description = "考试类型：1入驻培训 2服务意识 3服务项SOP")
    private Integer examType;

    @Schema(description = "服务类型id（SOP 考试）")
    private Long serveTypeId;

    @Schema(description = "考卷标题")
    private String title;

    @Schema(description = "题目数")
    private Integer questionCount;

    @Schema(description = "通过分数")
    private Integer passScore;

    @Schema(description = "是否已通过")
    private Boolean passed;

    @Schema(description = "被拦截/未配置原因（可参加为空）")
    private String blockReason;
}
