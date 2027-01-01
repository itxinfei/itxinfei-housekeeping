package com.itxinfei.housekeeping.market.model.domain;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券id
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

    /**
     * 优惠券的拥有者
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 用户手机号
     */
    private String userPhone;

    /**
     * 活动id
     */
    private Long activityId;

    /**
     * 使用类型，1：满减，2：折扣
     */
    private Integer type;

    /**
     * 折扣
     */
    private Integer discountRate;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 满减金额
     */
    private BigDecimal amountCondition;

    /**
     * 有效期
     */
    private LocalDateTime validityTime;

    /**
     * 使用时间
     */
    private LocalDateTime useTime;

    /**
     * 优惠券状态，1:未使用，2:已使用，3:已过期，4:已作废
     */
    private Integer status;

    /**
     * 作废原因（运营手动作废时写入）
     */
    private String voidReason;

    /**
     * 作废操作人id
     */
    private String voidBy;

    /**
     * 作废操作人姓名
     */
    private String voidName;

    /**
     * 作废时间
     */
    private LocalDateTime voidTime;

    /**
     * 订单id
     */
    private String ordersId;

    /**
     * 券发行方：1平台、2机构（缺失按平台券处理并告警）
     */
    private Integer issuerType;

    /**
     * 发行机构id（issuer_type=2 时必填，平台券为 null）
     */
    private Long issuerId;

    /**
     * 本券实际抵扣额（核销时写入，回退清空；用于支付时快照 coupon_paid）
     */
    private BigDecimal usedAmount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除
     */
    private Integer isDeleted;


}
