package com.itxinfei.housekeeping.orders.manager.service;

import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;

import java.math.BigDecimal;

/**
 * <p>
 * 阶梯折扣（S3-A2）：按近 N 个月完成单量定档，与权益包折扣取优、不叠加。
 * 规则、档位、开关全部读参数中心（marketing.pass.tier.*），改后即时生效。
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
public interface IDiscountTierService {

    /**
     * 统计用户近 windowMonths 个月内已完成单量（status=500 且无成功退款/退款中）
     *
     * @param userId      用户id
     * @param windowMonths 窗口月数
     * @return 完成单量
     */
    long countCompletedInWindow(Long userId, int windowMonths);

    /**
     * 我的阶梯折扣视图（C 端展示 + 下单页取价共用）
     *
     * @param userId 用户id
     * @return 折扣视图（含还差几单升档）
     */
    DiscountMyResDTO myDiscount(Long userId);

    /**
     * 当前生效的阶梯折扣率（1.0000 表示无折扣 / 功能关闭）
     *
     * @param userId 用户id
     * @return 折扣率
     */
    BigDecimal resolveRate(Long userId);
}
