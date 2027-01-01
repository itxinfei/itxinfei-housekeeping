package com.itxinfei.housekeeping.market.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户持有的次卡/权益包（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pass_user")
public class PassUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 模板id
     */
    private Long templateId;

    /**
     * 模板名称快照
     */
    private String templateName;

    /**
     * 总次数
     */
    private Integer totalCount;

    /**
     * 剩余次数
     */
    private Integer remainCount;

    /**
     * 折扣率快照
     */
    private BigDecimal discountRate;

    /**
     * 免上门费快照（07 方案：发放时从模板复制）
     */
    private Integer freeVisitFee;

    /**
     * 到期时间
     */
    private LocalDateTime expireTime;

    /**
     * 状态，0：可用，1：已用完，2：已过期，3：已作废
     */
    private Integer status;

    /**
     * 是否已删除，0：未删除，1：已删除
     */
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
