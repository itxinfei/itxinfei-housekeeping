package com.itxinfei.housekeeping.customer.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 交卷结果（S4-B3）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "交卷结果")
public class CertExamSubmitResDTO {

    @Schema(description = "考卷id")
    private Long examId;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "是否通过")
    private Boolean passed;

    @Schema(description = "通过分数")
    private Integer passScore;
}
