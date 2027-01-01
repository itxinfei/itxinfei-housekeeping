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
 * 次卡核销记录（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pass_write_off")
public class PassWriteOff implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户次卡id
     */
    private Long passUserId;

    /**
     * 订单id
     */
    private Long ordersId;

    /**
     * 抵扣金额（次卡折扣部分）
     */
    private BigDecimal discountAmount;

    /**
     * 本次免掉的上门费（07 方案：供对账/回退核对）
     */
    private BigDecimal freeVisitFeeAmount;

    /**
     * 是否已回退，0：未回退，1：已回退
     */
    private Integer isRollback;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
