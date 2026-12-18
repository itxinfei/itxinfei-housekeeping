package com.itxinfei.housekeeping.trade.handler.alipay;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付宝的扫描支付（当面付 precreate）实现。
 * <p>
 * 迁移到官方 SDK 后与 EasySDK 的差异有两点，注意别改回去：
 * 1. notify_url 必须显式挂在请求上（EasySDK 是从全局 Config 带过去的）；
 * 2. 返回体是强类型，二维码直接取 {@code getQrCode()}，不再从 http body 里解 JSON。
 */
@Slf4j
@Component("aliNativePayHandler")
@PayChannel(type = PayChannelEnum.ALI_PAY)
public class AliNativePayHandler implements NativePayHandler {

    @Override
    public void createDownLineTrading(Trading tradingEntity) throws CommonException {
        // 注解 com.itxinfei.housekeeping.trade.annotation.PayChannel 与实体 PayChannel 同名，这里用全限定名避免歧义
        com.itxinfei.housekeeping.trade.model.domain.PayChannel payChannel = AlipayConfig.getPayChannel(tradingEntity.getEnterpriseId());
        AlipayClient client = AlipayConfig.getClient(tradingEntity.getEnterpriseId());

        AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
        request.setBizContent(JSONUtil.createObj()
                //商户订单号，用交易单号，回调与查询都靠它定位
                .set("out_trade_no", Convert.toStr(tradingEntity.getTradingOrderNo()))
                .set("total_amount", Convert.toStr(tradingEntity.getTradingAmount()))
                .set("subject", StrUtil.blankToDefault(tradingEntity.getMemo(), "心飞上门维修订单"))
                .toString());
        //异步通知地址：渠道表里配错了会 404，这里不再兜底猜测
        if (StrUtil.isNotBlank(payChannel.getNotifyUrl())) {
            request.setNotifyUrl(payChannel.getNotifyUrl());
        }

        AlipayTradePrecreateResponse response;
        try {
            response = client.execute(request);
        } catch (Exception e) {
            log.error("支付宝统一下单创建失败：tradingEntity = {}", tradingEntity, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_PAY_FAIL.getValue());
        }

        tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(response));
        //受理结果【只表示请求是否成功，而不是支付是否成功】
        if (response.isSuccess() && StrUtil.isNotBlank(response.getQrCode())) {
            tradingEntity.setPlaceOrderCode(response.getCode());
            tradingEntity.setPlaceOrderMsg(response.getQrCode());
            tradingEntity.setTradingState(TradingStateEnum.FKZ);
            return;
        }
        log.error("支付宝下单受理失败：tradingOrderNo = {}, code = {}, subCode = {}, subMsg = {}",
                tradingEntity.getTradingOrderNo(), response.getCode(), response.getSubCode(), response.getSubMsg());
        throw new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.format("支付宝下单失败：{} {}",
                StrUtil.blankToDefault(response.getSubCode(), response.getCode()),
                StrUtil.blankToDefault(response.getSubMsg(), response.getMsg())));
    }
}
