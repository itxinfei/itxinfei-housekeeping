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
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.JsapiPayHandler;
import com.itxinfei.housekeeping.trade.handler.wechat.bean.JsapiPayParam;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 微信 JSAPI 支付的实现，基于 WxJava 的 V3 下单接口。
 * <p>
 * JSAPI 的前端签名（paySign）由 WxJava 的 JsapiResult 直接给出，不再手工拼 SHA256withRSA。
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
@Component("wechatJsapiPayHandler")
@PayChannel(type = PayChannelEnum.WECHAT_PAY)
@Slf4j
public class WechatJsapiPayHandler implements JsapiPayHandler {

    @Resource
    private WechatPayServiceFactory wechatPayServiceFactory;

    @Override
    public void createJsapiTrading(Trading tradingEntity) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(tradingEntity.getEnterpriseId());

        WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
        request.setAppid(wxPayService.getConfig().getAppId());
        request.setMchid(wxPayService.getConfig().getMchId());
        request.setDescription(StrUtil.blankToDefault(tradingEntity.getMemo(), "上门维修服务订单"));
        request.setOutTradeNo(Convert.toStr(tradingEntity.getTradingOrderNo()));
        request.setNotifyUrl(wxPayService.getConfig().getNotifyUrl());
        WxPayUnifiedOrderV3Request.Amount amount = new WxPayUnifiedOrderV3Request.Amount();
        amount.setTotal(Convert.toInt(NumberUtil.mul(tradingEntity.getTradingAmount(), 100)));
        amount.setCurrency("CNY");
        request.setAmount(amount);
        WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
        payer.setOpenid(tradingEntity.getOpenId());
        request.setPayer(payer);

        try {
            WxPayUnifiedOrderV3Result.JsapiResult result = wxPayService.createOrderV3(TradeTypeEnum.JSAPI, request);
            tradingEntity.setPlaceOrderCode("200");
            // jsapi 发起支付需要的预支付 id
            tradingEntity.setPlaceOrderMsg(result.getPrepayId());
            tradingEntity.setTradingState(TradingStateEnum.FKZ);

            // 封装 JSAPI 调起支付的参数（给前端使用），签名由微信 SDK 生成
            JsapiPayParam jsapiPayParam = JsapiPayParam.builder()
                    .appId(result.getAppId())
                    .timeStamp(Convert.toLong(result.getTimeStamp()))
                    .nonceStr(result.getNonceStr())
                    .packages(result.getPackageValue())
                    .paySign(result.getPaySign())
                    .build();
            tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(jsapiPayParam));
        } catch (WxPayException e) {
            log.error("微信 JSAPI 下单失败：tradingOrderNo={}", tradingEntity.getTradingOrderNo(), e);
            throw WechatPayServiceFactory.toBizException("微信 JSAPI 下单", e,
                    TradingEnum.NATIVE_PAY_FAIL.getValue());
        }
    }
}
