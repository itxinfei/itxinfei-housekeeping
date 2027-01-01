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
 * 评价表
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("evaluation")
public class Evaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 评价类型id，6：服务评价，7：师傅评价
     */
    private String targetTypeId;

    /**
     * 评价对象id，服务评价-服务项id，师傅评价-服务人员/机构id
     */
    private String targetId;

    /**
     * 评价对象名称
     */
    private String targetName;

    /**
     * 关联id（订单id）
     */
    private String relationId;

    /**
     * 所属人id
     */
    private String ownerId;

    /**
     * 评价人id
     */
    private String evaluatorId;

    /**
     * 评价人昵称
     */
    private String evaluatorName;

    /**
     * 评价人头像
     */
    private String evaluatorAvatar;

    /**
     * 是否匿名，0：不匿名，1：匿名
     */
    private Integer isAnonymous;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片列表，逗号分隔
     */
    private String pictureArray;

    /**
     * 评分项列表（JSON）
     */
    private String scoreArray;

    /**
     * 总分
     */
    private Double totalScore;

    /**
     * 评价等级，1：差评，2：中评，3：好评
     */
    private Integer scoreLevel;

    /**
     * 点赞数
     */
    private Integer likeNumber;

    /**
     * 回复数
     */
    private Integer replyNumber;

    /**
     * 追评内容（CU-EVL-002）
     */
    private String appendContent;

    /**
     * 追评图片列表，逗号分隔（CU-EVL-002）
     */
    private String appendPictureArray;

    /**
     * 追评时间（CU-EVL-002）
     */
    private LocalDateTime appendTime;

    /**
     * 运营/商家回复内容
     */
    private String replyContent;

    /**
     * 回复时间
     */
    private LocalDateTime replyTime;

    /**
     * 回复人
     */
    private String replyBy;

    /**
     * 审核状态，0：待审，1：通过，2：驳回（GAP-EVL-001 人工队列）
     */
    private Integer auditStatus;

    /**
     * 审核人
     */
    private String auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核备注/驳回原因
     */
    private String auditRemark;

    /**
     * 是否已删除，0：未删除，1：已删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
