package com.itxinfei.housekeeping.customer.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 评价举报表
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("evaluation_report")
public class EvaluationReport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 评价id
     */
    private String evaluationId;

    /**
     * 举报人id
     */
    private String reportUserId;

    /**
     * 业务类型，1：评价，3：回复
     */
    private Integer bizType;

    /**
     * 举报原因
     */
    private Integer reason;

    /**
     * 处理状态，0：待处理，1：已处理，2：驳回举报
     */
    private Integer status;

    /**
     * 举报图片（逗号分隔，预留）
     */
    private String reportPictures;

    /**
     * 处理人id
     */
    private String handleBy;

    /**
     * 处理人姓名
     */
    private String handleName;

    /**
     * 处理说明
     */
    private String handleRemark;

    /**
     * 处理结果：1 隐藏评价/警告用户，2 驳回举报
     */
    private Integer handleResult;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
