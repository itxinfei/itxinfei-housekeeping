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
 * 准入考试题目（S4-B3，客观题自动判分）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cert_exam_question")
public class CertExamQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 考卷id
     */
    private Long examId;

    /**
     * 题型：1单选 2多选 3判断
     */
    private Integer questionType;

    /**
     * 题干
     */
    private String stem;

    /**
     * 选项（JSON：[{key,label}]）
     */
    private String options;

    /**
     * 正确答案（选项 key 或判断 true/false，多选用逗号分隔）
     */
    private String answer;

    /**
     * 本题分值
     */
    private Integer score;

    /**
     * 排序号
     */
    private Integer sortNo;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
