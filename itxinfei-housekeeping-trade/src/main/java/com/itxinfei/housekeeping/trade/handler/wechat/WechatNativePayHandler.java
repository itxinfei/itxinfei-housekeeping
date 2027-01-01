package com.itxinfei.housekeeping.trade.handler.wechat;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.config.WechatPayServiceFactory;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 微信二维码支付（Native），基于 WxJava 的 V3 下单接口。
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
@Component("wechatNativePayHandler")
@PayChannel(type = PayChannelEnum.WECHAT_PAY)
@Slf4j
public class WechatNativePayHandler implements NativePayHandler {

    @Resource
    private WechatPayServiceFactory wechatPayServiceFactory;

    @Override
    public void createDownLineTrading(Trading tradingEntity) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(tradingEntity.getEnterpriseId());

        WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
        request.setAppid(wxPayService.getConfig().getAppId());
        request.setMchid(wxPayService.getConfig().getMchId());
        request.setDescription(StrUtil.blankToDefault(tradingEntity.getMemo(), "上门维修服务订单"));
        request.setOutTradeNo(Convert.toStr(tradingEntity.getTradingOrderNo()));
        request.setNotifyUrl(wxPayService.getConfig().getNotifyUrl());
        WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
        // 金额单位：分
        amount.setTotal(Convert.toInt(NumberUtil.mul(tradingEntity.getTradingAmount(), 100)));
        amount.setCurrency("CNY");
        request.setAmount(amount);

        try {
            WxPayUnifiedOrderV3Result result = wxPayService.createOrderV3(TradeTypeEnum.NATIVE, request);
            // 指定统一下单 code
            tradingEntity.setPlaceOrderCode("200");
            // 二维码需要展现的信息（weixin://wxpay/bizpayurl?...）
            tradingEntity.setPlaceOrderMsg(result.getCodeUrl());
            // 指定统一下单 json 字符串
            tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(result));
        } catch (WxPayException e) {
            log.error("微信 Native 下单失败：tradingOrderNo={}", tradingEntity.getTradingOrderNo(), e);
            throw WechatPayServiceFactory.toBizException("微信 Native 下单", e,
                    TradingEnum.NATIVE_PAY_FAIL.getValue());
        }
    }
}
