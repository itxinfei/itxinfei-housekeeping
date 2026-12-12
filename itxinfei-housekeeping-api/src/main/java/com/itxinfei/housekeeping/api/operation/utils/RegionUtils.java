package com.itxinfei.housekeeping.api.operation.utils;

import com.itxinfei.housekeeping.common.constants.UserType;

import java.math.BigDecimal;

/**
 * 区域相关的工具
 *
 * @deprecated 佣金率已迁入参数中心（`commission.staff.rate` / `commission.institution.rate`，存小数），
 * 本工具按百分数 /100 折算属旧版遗留，仅迁移脚本可调用，业务代码禁止使用。见施工单 20 S4-A2。
 */
@Deprecated
public class RegionUtils {

    /**
     * 根据用户计算拥挤比例
     *
     * @deprecated 佣金率改读参数中心，本方法仅迁移期保留，业务代码不得调用。
     * @param userType
     * @param institutionStaffCommissionRate
     * @param serveStaffCommissionRate
     * @return
     */
    @Deprecated
    public static BigDecimal calculateCommissionRate(Integer userType, Double institutionStaffCommissionRate, Double serveStaffCommissionRate) {
        if (userType.equals(UserType.INSTITUTION) && institutionStaffCommissionRate != null) {
            return new BigDecimal(institutionStaffCommissionRate / 100);
        } else if (userType.equals(UserType.WORKER) && serveStaffCommissionRate != null) {
            return new BigDecimal(serveStaffCommissionRate / 100);
        } else {
            return BigDecimal.ZERO;
        }
    }
}
