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
 * 考试记录（S4-B1）。
 *
 * <p>客观题交卷即算分；通过后回写 {@link ProviderCertMaterial}（cert_type=5, verify_status=1），
 * 不另建"是否通过考试"的表（单一事实来源，施工单 §7）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("cert_exam_record")
public class CertExamRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 服务人员/机构id
     */
    private Long providerId;

    /**
     * 考卷id
     */
    private Long examId;

    /**
     * 得分
     */
    private Integer score;

    /**
     * 是否通过：0否 1是
     */
    private Integer passed;

    /**
     * 第几次作答
     */
    private Integer attemptNo;

    /**
     * 答题记录（JSON）
     */
    private String answers;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
