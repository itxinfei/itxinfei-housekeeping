package com.xinfei.orders.base.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.math.BigDecimal;

/**
 * 券分摊比例解析器（20-Sprint4 §4.3）。
 *
 * <p>支付成功时按当时配置计算基线比例并快照进订单状态机快照，结算只读快照、绝不读当前配置。
 * 参数按发行方二选一：平台券读 platformCouponAgencyShare/newPlatformCouponAgencyShare，
 * 机构券读 newAgencyCouponAgencyShare；同名同义旧新参数并存时新参数优先。
 *
 * <p>活动/机构维度覆盖：参数中心 OBJECT 级以 scope_value 承载对象维度，需调用方传 objectId，
 * 现有 {@link com.xinfei.api.foundations.SysConfigApi#get} 仅支持 key+cityCode，
 * 故本期先落 global/city 两级 + 发行方选择；待 foundations 提供带 objectId 的 resolve 接口后，
 * 由分配阶段二次覆盖补全「活动 > 机构 > 城市 > 平台」完整优先级（见 06 方案 §五）。
 *
 * @author itxinfei
 */
@Slf4j
@Component
public class CouponShareRateResolver {

    /** 平台券默认分摊比例（红线：缺失按平台券处理） */
    private static final BigDecimal PLATFORM_DEFAULT = BigDecimal.ZERO;
    /** 机构券默认分摊比例（配置缺省 1） */
    private static final BigDecimal AGENCY_DEFAULT = BigDecimal.ONE;

    // 与 foundations ConfigKeyDefinition 同名同义（避免 orders 反向依赖 foundations 实现模块）
    private static final String KEY_PLATFORM_COUPON_AGENCY_SHARE = "platformCouponAgencyShare";
    private static final String KEY_NEW_PLATFORM_COUPON_AGENCY_SHARE = "newPlatformCouponAgencyShare";
    private static final String KEY_NEW_AGENCY_COUPON_AGENCY_SHARE = "newAgencyCouponAgencyShare";

    @Resource
    private OrdersBaseConfigReader configReader;

    /**
     * 解析基线分摊比例（global/city 级 + 发行方选择）
     *
     * @param issuerType 券发行方：1平台、2机构
     * @param cityCode   下单城市编码，可为空
     * @return 分摊比例（0~1），异常或未命中返回发行方对应的兜底值
     */
    public BigDecimal resolveBaseline(Integer issuerType, String cityCode) {
        boolean agency = issuerType != null && issuerType == 2;
        BigDecimal rate;
        if (agency) {
            // 机构券：新参数优先；缺省 1（全额机构承担）
            rate = configReader.getDecimal(KEY_NEW_AGENCY_COUPON_AGENCY_SHARE, cityCode, null);
            if (rate == null) {
                log.warn("[券分摊] 机构券比例未配置，按默认 1 处理 cityCode={}", cityCode);
                rate = AGENCY_DEFAULT;
            }
        } else {
            // 平台券：新参数优先，旧参数兜底；缺省 0
            rate = configReader.getDecimal(KEY_NEW_PLATFORM_COUPON_AGENCY_SHARE, cityCode, null);
            if (rate == null) {
                rate = configReader.getDecimal(KEY_PLATFORM_COUPON_AGENCY_SHARE, cityCode, PLATFORM_DEFAULT);
            }
        }
        return rate;
    }
}
