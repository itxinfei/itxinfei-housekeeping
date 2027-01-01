package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.trade.mapper.PayAppMapper;
import com.itxinfei.housekeeping.trade.model.domain.PayApp;
import com.itxinfei.housekeeping.trade.service.PayAppService;
import org.springframework.stereotype.Service;

/**
 * 支付应用服务实现
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
public class PayAppServiceImpl extends ServiceImpl<PayAppMapper, PayApp> implements PayAppService {

    private static final int ENABLED = 1;

    @Override
    public PayApp findByAppKey(String appKey) {
        if (StrUtil.isBlank(appKey)) {
            return null;
        }
        LambdaQueryWrapper<PayApp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PayApp::getAppKey, appKey);
        return super.getOne(wrapper);
    }

    @Override
    public PayApp requireEnabled(String appKey) {
        PayApp payApp = findByAppKey(appKey);
        if (payApp == null) {
            throw new IllegalArgumentException("支付应用未注册：" + appKey + "，请先在 pay_app 表登记");
        }
        if (payApp.getStatus() == null || payApp.getStatus() != ENABLED) {
            throw new IllegalArgumentException("支付应用已停用：" + appKey);
        }
        return payApp;
    }
}
