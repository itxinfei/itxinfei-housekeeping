package com.itxinfei.housekeeping.orders.manager.service.support;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 阶梯折扣档位模型（S3-A2）：门槛升序、折扣率与门槛一一对应，档位求解与"下一档差距"只在此处算。
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-26
 */
public class DiscountTiers {

    /**
     * 单档定义：达到 threshold 单量即享 rate 折扣
     */
    public record Tier(int level, int threshold, BigDecimal rate) {
    }

    private final List<Tier> tiers;

    public DiscountTiers(List<Tier> tiersAsc) {
        List<Tier> copy = new ArrayList<>(tiersAsc);
        copy.sort((a, b) -> Integer.compare(a.threshold(), b.threshold()));
        this.tiers = Collections.unmodifiableList(copy);
    }

    /**
     * 当前单量命中的最高档位；未达首档返回 null
     */
    public Tier current(long completedOrders) {
        Tier hit = null;
        for (Tier t : tiers) {
            if (completedOrders >= t.threshold()) {
                hit = t;
            } else {
                break;
            }
        }
        return hit;
    }

    /**
     * 下一档（比当前档位高一档）；已是最高档或无档位配置时返回 null
     */
    public Tier next(Tier current) {
        if (current == null) {
            return tiers.isEmpty() ? null : tiers.get(0);
        }
        for (int i = 0; i < tiers.size(); i++) {
            if (tiers.get(i).level() == current.level()) {
                return i + 1 < tiers.size() ? tiers.get(i + 1) : null;
            }
        }
        return null;
    }
}
