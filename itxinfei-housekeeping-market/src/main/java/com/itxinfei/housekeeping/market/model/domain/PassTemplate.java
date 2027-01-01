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
 * 次卡/权益包模板（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pass_template")
public class PassTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 总次数
     */
    private Integer totalCount;

    /**
     * 折扣率（如 0.90 表示九折）
     */
    private BigDecimal discountRate;

    /**
     * 是否免上门费（07 方案：1 免，发放时复制到 pass_user）
     */
    private Integer freeVisitFee;

    /**
     * 有效天数（自发放起）
     */
    private Integer validDays;

    /**
     * 状态，0：禁用，1：启用
     */
    private Integer status;

    /**
     * 是否已删除，0：未删除，1：已删除
     */
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
