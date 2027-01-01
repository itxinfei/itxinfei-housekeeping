package com.itxinfei.housekeeping.orders.manager.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.base.enums.OrderRefundStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.service.IDiscountTierService;
import com.itxinfei.housekeeping.orders.manager.service.support.DiscountTiers;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 阶梯折扣实现（S3-A2）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
@Service
@Slf4j
public class DiscountTierServiceImpl implements IDiscountTierService {

    /**
     * 参数中心：阶梯折扣开关（默认关闭，灰度期先关）
     */
    private static final String CONFIG_TIER_ENABLED = "marketing.pass.tier.enabled";
    private static final String CONFIG_RATE_T1 = "marketing.pass.tier.rate.t1";
    private static final String CONFIG_RATE_T2 = "marketing.pass.tier.rate.t2";
    private static final String CONFIG_RATE_T3 = "marketing.pass.tier.rate.t3";
    private static final String CONFIG_THRESHOLD_T1 = "marketing.pass.tier.threshold.t1";
    private static final String CONFIG_THRESHOLD_T2 = "marketing.pass.tier.threshold.t2";
    private static final String CONFIG_THRESHOLD_T3 = "marketing.pass.tier.threshold.t3";
    private static final String CONFIG_WINDOW_MONTHS = "marketing.pass.tier.windowMonths";

    /**
     * 无折扣
     */
    private static final BigDecimal NO_DISCOUNT = BigDecimal.ONE;

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private OrdersBaseConfigReader configReader;

    @Override
    public long countCompletedInWindow(Long userId, int windowMonths) {
        if (userId == null || userId <= 0) {
            return 0L;
        }
        LocalDateTime from = LocalDateTime.now().minusMonths(windowMonths);
        // 完成时间取实际服务完成时间，老数据回落预约时间；退款中/退款成功不计入
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId)
                .eq(Orders::getOrdersStatus, OrderStatusEnum.FINISHED.getStatus())
                .apply("COALESCE(real_serve_end_time, serve_start_time) >= {0}", from)
                .and(w -> w.isNull(Orders::getRefundStatus)
                        .or().notIn(Orders::getRefundStatus,
                                OrderRefundStatusEnum.REFUNDING.getStatus(),
                                OrderRefundStatusEnum.REFUND_SUCCESS.getStatus()));
        return ordersMapper.selectCount(wrapper);
    }

    @Override
    public DiscountMyResDTO myDiscount(Long userId) {
        boolean enabled = configReader.getBool(CONFIG_TIER_ENABLED, null, false);
        int windowMonths = configReader.getInt(CONFIG_WINDOW_MONTHS, null, 12);

        DiscountMyResDTO dto = new DiscountMyResDTO();
        dto.setUserId(userId);
        dto.setEnabled(enabled);
        dto.setWindowMonths(windowMonths);
        dto.setRate(NO_DISCOUNT);
        dto.setTier(0);
        if (!enabled) {
            return dto;
        }

        DiscountTiers tiers = loadTiers();
        long completed = countCompletedInWindow(userId, windowMonths);
        dto.setCompletedOrders(completed);

        DiscountTiers.Tier current = tiers.current(completed);
        if (current != null) {
            dto.setTier(current.level());
            dto.setRate(current.rate() == null ? NO_DISCOUNT : current.rate());
        }

        // 升档牵引：只给最近一档的差距
        DiscountTiers.Tier next = tiers.next(current);
        if (next != null) {
            dto.setNextTierRate(next.rate() == null ? NO_DISCOUNT : next.rate());
            dto.setOrdersToNextTier(Math.max(0L, (long) next.threshold() - completed));
        }
        return dto;
    }

    @Override
    public BigDecimal resolveRate(Long userId) {
        if (!configReader.getBool(CONFIG_TIER_ENABLED, null, false)) {
            return NO_DISCOUNT;
        }
        DiscountMyResDTO dto = myDiscount(userId);
        return dto.getRate() == null ? NO_DISCOUNT : dto.getRate();
    }

    /**
     * 载入档位配置（门槛 + 对应折扣率），未配置的档位跳过
     */
    private DiscountTiers loadTiers() {
        List<DiscountTiers.Tier> list = CollUtil.newArrayList();
        addTier(list, 1, CONFIG_THRESHOLD_T1, 3, CONFIG_RATE_T1);
        addTier(list, 2, CONFIG_THRESHOLD_T2, 8, CONFIG_RATE_T2);
        addTier(list, 3, CONFIG_THRESHOLD_T3, 15, CONFIG_RATE_T3);
        return new DiscountTiers(list);
    }

    private void addTier(List<DiscountTiers.Tier> list, int level, String thresholdKey,
                         int thresholdFallback, String rateKey) {
        int threshold = configReader.getInt(thresholdKey, null, thresholdFallback);
        BigDecimal rate = configReader.getDecimal(rateKey, null, null);
        if (rate != null && threshold > 0) {
            list.add(new DiscountTiers.Tier(level, threshold, rate));
        }
    }
}
