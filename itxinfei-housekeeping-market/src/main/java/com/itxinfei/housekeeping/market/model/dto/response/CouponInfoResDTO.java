package com.itxinfei.housekeeping.market.model.dto.response;



import com.baomidou.mybatisplus.annotation.IdType;

import com.baomidou.mybatisplus.annotation.TableId;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

import lombok.EqualsAndHashCode;

import lombok.experimental.Accessors;



import java.io.Serializable;

import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * <p>

 * 

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-09-16

 */

@Data

public class CouponInfoResDTO implements Serializable {



    @Schema(description = "优惠券id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long id;



    /**

     * 优惠券名称

     */

    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    @Schema(description = "用户姓名")

    private String userName;



    @Schema(description = "用户手机号")

    private String userPhone;



    /**

     * 活动id

     */

    @Schema(description = "活动id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long activityId;



    @Schema(description = "使用类型，1：满减，2：折扣", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer type;



    /**

     * 折扣

     */

    @Schema(description = "折扣")

    private Integer discountRate;



    /**

     * 优惠金额

     */

    @Schema(description = "优惠金额")

    private BigDecimal discountAmount;



    /**

     * 满减金额

     */

    @Schema(description = "满减条件,0:表示无门槛", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal amountCondition;



    /**

     * 有效期

     */

    @Schema(description = "优惠券过期时间")

    private LocalDateTime validityTime;



    @Schema(description = "使用时间")

    private LocalDateTime useTime;



    /**

     * 优惠券状态，1:未使用，2:已使用，3:已过期

     */

    @Schema(description = "优惠券状态，1:未使用，2:已使用，3:已过期")

    private Integer status;



    /**

     * 订单id

     */

    private String ordersId;



    /**

     * 创建时间

     */

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime createTime;



    /**

     * 更新时间

     */

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)

    private LocalDateTime updateTime;



}

