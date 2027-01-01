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
 * 准入考试考卷（S4-B1）。
 *
 * <p>三关：1 入驻培训 → 2 服务意识 → 3 服务项 SOP（按 serve_type 隔离）；
 * 考卷未配置时允许跳过（见施工单 §9.1），不得伪造通过。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cert_exam")
public class CertExam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 考试类型：1入驻培训 2服务意识 3服务项SOP
     */
    private Integer examType;

    /**
     * SOP 考试按服务类型，其余考试为空
     */
    private Long serveTypeId;

    /**
     * 考卷版本
     */
    private Integer version;

    /**
     * 考卷标题
     */
    private String title;

    /**
     * 题目数
     */
    private Integer questionCount;

    /**
     * 通过分数
     */
    private Integer passScore;

    /**
     * 状态：1启用 0停用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
