package com.xinfei.customer.model.domain;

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
 * @author itxinfei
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
     * 处理状态，0：待处理，1：已处理
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
