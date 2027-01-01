package com.itxinfei.housekeeping.customer.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 运营端评价举报条目（OP-EVL-002）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价举报条目")
public class EvaluationReportResDTO {

    @Schema(description = "举报记录id")
    private Long id;

    @Schema(description = "评价id")
    private String evaluationId;

    @Schema(description = "举报人id")
    private String reportUserId;

    @Schema(description = "业务类型：1 评价，3 回复")
    private Integer bizType;

    @Schema(description = "举报原因")
    private Integer reason;

    @Schema(description = "处理状态：0 待处理，1 已处理，2 驳回举报")
    private Integer status;

    @Schema(description = "举报图片（逗号分隔）")
    private String reportPictures;

    @Schema(description = "处理人id")
    private String handleBy;

    @Schema(description = "处理人姓名")
    private String handleName;

    @Schema(description = "处理说明")
    private String handleRemark;

    @Schema(description = "处理结果：1 隐藏评价/警告用户，2 驳回举报")
    private Integer handleResult;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "举报时间")
    private LocalDateTime createTime;

    @Schema(description = "评价对象名称")
    private String targetName;

    @Schema(description = "评价等级：1 差评，2 中评，3 好评")
    private Integer scoreLevel;

    @Schema(description = "评价内容摘要")
    private String content;

    @Schema(description = "订单id")
    private String relationId;
}
