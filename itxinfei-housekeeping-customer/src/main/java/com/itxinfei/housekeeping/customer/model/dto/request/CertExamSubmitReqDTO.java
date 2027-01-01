package com.itxinfei.housekeeping.customer.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 交卷请求（S4-B3）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "交卷请求")
public class CertExamSubmitReqDTO {

    /**
     * 答题：题目id → 所选答案（单选/判断为单值，多选为多值）。
     */
    @Schema(description = "答题映射：题目id → 所选答案")
    private Map<Long, List<String>> answers;
}
