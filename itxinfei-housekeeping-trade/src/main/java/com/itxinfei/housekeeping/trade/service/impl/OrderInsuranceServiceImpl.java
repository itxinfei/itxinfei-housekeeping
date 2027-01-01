package com.itxinfei.housekeeping.trade.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.api.trade.dto.response.InsuranceResDTO;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.utils.IdUtils;
import com.itxinfei.housekeeping.common.utils.JsonUtils;
import com.itxinfei.housekeeping.trade.enums.InsuranceStatusEnum;
import com.itxinfei.housekeeping.trade.mapper.OrderInsuranceMapper;
import com.itxinfei.housekeeping.trade.model.domain.OrderInsurance;
import com.itxinfei.housekeeping.trade.service.IOrderInsuranceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单保障实现（需求文档 26 §3）
 * <p>本期只做 provider=internal 的"平台保障"版：不出真保单、不向保司结算，对外文案必须写"平台保障"。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Slf4j
@Service
public class OrderInsuranceServiceImpl extends ServiceImpl<OrderInsuranceMapper, OrderInsurance> implements IOrderInsuranceService {

    private static final String PROVIDER_NONE = "none";
    private static final String PROVIDER_INTERNAL = "internal";
    private static final String POLICY_PREFIX_INTERNAL = "PF";

    @Resource
    private SysConfigApi sysConfigApi;

    @Override
    public void registerOnPaid(Long ordersId, Long tradingOrderNo) {
        if (ordersId == null) {
            return;
        }
        if (!cfgBool("insurance.enabled", false)) {
            return;
        }
        String provider = cfg("insurance.provider", PROVIDER_NONE);
        if (PROVIDER_NONE.equals(provider)) {
            log.info("保险开关已开但 provider=none，订单 {} 不出保障", ordersId);
            return;
        }
        if (get(ordersId) != null) {
            return;
        }
        int beforeHours = cfgInt("insurance.coverageBeforeHours", 2);
        int afterDays = cfgInt("insurance.coverageAfterDays", 3);
        String productCode = cfg("insurance.productCode", "");

        OrderInsurance insurance = new OrderInsurance()
                .setId(IdUtils.getSnowflakeNextId())
                .setOrdersId(ordersId)
                .setTradingOrderNo(tradingOrderNo == null ? "" : tradingOrderNo.toString())
                .setInsurerCode(provider)
                .setProductCode(productCode)
                .setPremium(cfgDecimal("insurance.premiumPerOrder", BigDecimal.ZERO))
                .setCoverageJson(buildCoverage(provider, beforeHours, afterDays))
                .setStatus(InsuranceStatusEnum.WAIT_ISSUE.getStatus())
                .setRetryCount(0)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        try {
            save(insurance);
        } catch (DuplicateKeyException e) {
            log.info("订单 {} 已存在保障记录，跳过", ordersId);
            return;
        }
        try {
            issue(ordersId);
        } catch (Exception e) {
            log.error("订单 {} 出保障失败，留待重试任务", ordersId, e);
        }
    }

    @Override
    public OrderInsurance issue(Long ordersId) {
        OrderInsurance insurance = get(ordersId);
        if (insurance == null) {
            return null;
        }
        if (InsuranceStatusEnum.EFFECTIVE.getStatus().equals(insurance.getStatus())) {
            return insurance;
        }
        int retryMax = cfgInt("insurance.retryMax", 3);
        int retryCount = insurance.getRetryCount() == null ? 0 : insurance.getRetryCount();

        if (PROVIDER_INTERNAL.equals(insurance.getInsurerCode())) {
            int afterDays = cfgInt("insurance.coverageAfterDays", 3);
            LocalDateTime now = LocalDateTime.now();
            insurance.setPolicyNo(POLICY_PREFIX_INTERNAL + insurance.getOrdersId())
                    .setStatus(InsuranceStatusEnum.EFFECTIVE.getStatus())
                    .setEffectiveAt(now)
                    .setExpireAt(now.plusDays(afterDays))
                    .setFailReason(null)
                    .setUpdateTime(now);
            updateById(insurance);
            return insurance;
        }
        // 除 internal 外的保司渠道尚未接入：记录失败并累计重试，超限后置失败等人工处理
        retryCount++;
        insurance.setRetryCount(retryCount)
                .setFailReason("保司渠道未接入：" + insurance.getInsurerCode())
                .setStatus(retryCount >= retryMax ? InsuranceStatusEnum.FAILED.getStatus() : InsuranceStatusEnum.WAIT_ISSUE.getStatus())
                .setUpdateTime(LocalDateTime.now());
        updateById(insurance);
        return insurance;
    }

    @Override
    public OrderInsurance cancel(Long ordersId) {
        OrderInsurance insurance = get(ordersId);
        if (insurance == null) {
            return null;
        }
        if (InsuranceStatusEnum.CANCELED.getStatus().equals(insurance.getStatus())) {
            return insurance;
        }
        if (!InsuranceStatusEnum.EFFECTIVE.getStatus().equals(insurance.getStatus())) {
            return insurance;
        }
        insurance.setStatus(InsuranceStatusEnum.CANCELED.getStatus())
                .setUpdateTime(LocalDateTime.now());
        updateById(insurance);
        return insurance;
    }

    @Override
    public OrderInsurance claim(Long ordersId) {
        OrderInsurance insurance = get(ordersId);
        if (insurance == null) {
            throw new BadRequestException("该订单没有保障记录，不能走保险");
        }
        if (InsuranceStatusEnum.CLAIMED.getStatus().equals(insurance.getStatus())) {
            return insurance;
        }
        if (!InsuranceStatusEnum.EFFECTIVE.getStatus().equals(insurance.getStatus())) {
            throw new BadRequestException("保障未生效或已退保，不能走保险");
        }
        insurance.setStatus(InsuranceStatusEnum.CLAIMED.getStatus())
                .setUpdateTime(LocalDateTime.now());
        updateById(insurance);
        return insurance;
    }

    @Override
    public OrderInsurance get(Long ordersId) {
        // 不用 last("limit 1")：全局分页拦截器会再追加 LIMIT，与手写 limit 叠加成非法 SQL（见 05 清单 P1-3）
        List<OrderInsurance> list = lambdaQuery()
                .eq(OrderInsurance::getOrdersId, ordersId)
                .list();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int retryPending(int limit) {
        // 不用 last("limit N")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        List<OrderInsurance> list = lambdaQuery()
                .in(OrderInsurance::getStatus, InsuranceStatusEnum.WAIT_ISSUE.getStatus(), InsuranceStatusEnum.FAILED.getStatus())
                .list()
                .stream().limit(limit).toList();
        int count = 0;
        for (OrderInsurance insurance : list) {
            try {
                issue(insurance.getOrdersId());
                count++;
            } catch (Exception e) {
                log.error("保障重试失败 ordersId={}", insurance.getOrdersId(), e);
            }
        }
        return count;
    }

    @Override
    public InsuranceResDTO toResDTO(OrderInsurance insurance) {
        InsuranceStatusEnum statusEnum = InsuranceStatusEnum.codeOf(insurance.getStatus());
        return new InsuranceResDTO()
                .setOrdersId(insurance.getOrdersId())
                .setInsurerCode(insurance.getInsurerCode())
                .setProductCode(insurance.getProductCode())
                .setPolicyNo(insurance.getPolicyNo())
                .setPremium(insurance.getPremium())
                .setCoverageJson(insurance.getCoverageJson())
                .setStatus(insurance.getStatus())
                .setStatusDesc(statusEnum == null ? null : statusEnum.getConsumerDesc())
                .setRealPolicy(!PROVIDER_INTERNAL.equals(insurance.getInsurerCode())
                        && InsuranceStatusEnum.EFFECTIVE.getStatus().equals(insurance.getStatus()))
                .setEffectiveAt(insurance.getEffectiveAt())
                .setExpireAt(insurance.getExpireAt())
                .setFailReason(insurance.getFailReason());
    }

    private String buildCoverage(String provider, int beforeHours, int afterDays) {
        Map<String, Object> coverage = new LinkedHashMap<>();
        coverage.put("provider", provider);
        coverage.put("title", PROVIDER_INTERNAL.equals(provider) ? "平台保障" : "订单保险");
        coverage.put("scope", "上门服务过程中的人身意外与客户财产损失");
        coverage.put("coverageBeforeHours", beforeHours);
        coverage.put("coverageAfterDays", afterDays);
        coverage.put("claim", "通过订单售后工单发起，平台审核后赔付");
        return JsonUtils.toJsonStr(coverage);
    }

    private String cfg(String key, String defaultValue) {
        try {
            String value = sysConfigApi.get(key, null);
            return StringUtils.hasText(value) ? value.trim() : defaultValue;
        } catch (Exception e) {
            log.warn("读取参数 {} 失败，使用兜底 {}", key, defaultValue);
            return defaultValue;
        }
    }

    private boolean cfgBool(String key, boolean defaultValue) {
        return Boolean.parseBoolean(cfg(key, String.valueOf(defaultValue)));
    }

    private int cfgInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(cfg(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private BigDecimal cfgDecimal(String key, BigDecimal defaultValue) {
        try {
            return new BigDecimal(cfg(key, defaultValue.toPlainString()));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
