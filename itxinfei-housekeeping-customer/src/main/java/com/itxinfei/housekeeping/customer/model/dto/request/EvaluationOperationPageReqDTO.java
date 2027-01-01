package com.itxinfei.housekeeping.customer.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 运营端评价分页查询请求
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端评价分页查询请求")
public class EvaluationOperationPageReqDTO extends PageQueryDTO {

    @Schema(description = "评价类型id，6：服务评价，7：师傅评价")
    private String targetTypeId;

    @Schema(description = "评价对象id")
    private String targetId;

    @Schema(description = "评价等级，1：差评，2：中评，3：好评")
    private Integer scoreLevel;

    @Schema(description = "审核状态，0：待审，1：通过，2：驳回")
    private Integer auditStatus;

    @Schema(description = "关键词，匹配评价内容/对象名称/评价人昵称")
    private String keyword;

    @Schema(description = "评价时间下限")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime minTime;

    @Schema(description = "评价时间上限")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime maxTime;
}
