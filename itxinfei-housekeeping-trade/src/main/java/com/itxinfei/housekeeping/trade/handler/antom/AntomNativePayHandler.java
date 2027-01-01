package com.itxinfei.housekeeping.trade.handler.antom;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.global.api.AlipayClient;
import com.alipay.global.api.exception.AlipayApiException;
import com.alipay.global.api.model.Result;
import com.alipay.global.api.model.ResultStatusType;
import com.alipay.global.api.model.ams.Amount;
import com.alipay.global.api.model.ams.Buyer;
import com.alipay.global.api.model.ams.Order;
import com.alipay.global.api.model.ams.ProductCodeType;
import com.alipay.global.api.model.constants.ProductSceneConstants;
import com.alipay.global.api.request.ams.pay.AlipayPaymentSessionRequest;
import com.alipay.global.api.response.ams.pay.AlipayPaymentSessionResponse;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.config.AntomApiLogger;
import com.itxinfei.housekeeping.trade.config.AntomPayProperties;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Antom 跨境收单：CKP Hosted（托管收银台）。
 * <p>
 * createPaymentSession 返回的 normalUrl 就是可扫码/可跳转的收银台地址，直接写进 placeOrderMsg，
 * 前端沿用现有二维码渲染逻辑即可；买家在 Antom 托管页完成支付，结果以异步通知为准，
 * 同步跳转（redirect）不作为最终支付状态。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("antomNativePayHandler")
@PayChannel(type = PayChannelEnum.ANTOM)
public class AntomNativePayHandler implements NativePayHandler {

    @Resource
    private AntomPayProperties antomPayProperties;

    @Resource
    private AntomApiLogger antomApiLogger;

    /**
     * clientId 未配置时 Bean 不存在，这里允许为空，调用时给出明确提示。
     */
    @Autowired(required = false)
    @Qualifier("antomAlipayClient")
    private AlipayClient antomAlipayClient;

    @Override
    public void createDownLineTrading(Trading tradingEntity) throws CommonException {
        if (this.antomAlipayClient == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    "ANTOM 渠道未配置：缺少 xinfei.antom.client-id / merchant-private-key / antom-public-key");
        }
        if (StrUtil.isBlank(this.antomPayProperties.getNotifyUrl())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "ANTOM 渠道未配置异步通知地址 xinfei.antom.notify-url");
        }
        // Antom 的 createPaymentSession 把 paymentRedirectUrl 当必填参数，缺了直接 PARAM_ILLEGAL
        if (StrUtil.isBlank(this.antomPayProperties.getRedirectUrl())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "ANTOM 渠道未配置同步跳转地址 xinfei.antom.redirect-url");
        }
        AlipayPaymentSessionRequest request = this.buildRequest(tradingEntity);
        this.antomApiLogger.request("createPaymentSession", JSONUtil.toJsonStr(request));
        AlipayPaymentSessionResponse response;
        try {
            response = this.antomAlipayClient.execute(request);
        } catch (AlipayApiException e) {
            log.error("Antom 收银台会话创建失败：tradingOrderNo = {}", tradingEntity.getTradingOrderNo(), e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_PAY_FAIL.getValue());
        }
        this.antomApiLogger.response("createPaymentSession", JSONUtil.toJsonStr(response));
        if (response == null || response.getResult() == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom 无响应结果，需先查询支付状态再重试");
        }
        Result result = response.getResult();
        // resultStatus=S 只表示会话创建成功，不等于买家已付款
        if (ResultStatusType.S == result.getResultStatus() && StrUtil.isNotBlank(response.getNormalUrl())) {
            tradingEntity.setPlaceOrderCode(result.getResultCode());
            // normalUrl 带 sessionData，长度 1.5k 左右，place_order_msg 只有 varchar(255)，只存摘要
            tradingEntity.setPlaceOrderMsg("Antom 收银台会话已创建");
            // 完整响应（含 normalUrl）落 place_order_json，跳转地址直接放 qr_code：CKP 是托管收银台，
            // 买家需要的是可打开的 URL 而不是扫码图，前端拿到 qrCode 直接跳转即可
            tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(response));
            tradingEntity.setQrCode(response.getNormalUrl());
            tradingEntity.setTradingState(TradingStateEnum.FKZ);
            return;
        }
        log.error("Antom 下单受理失败：tradingOrderNo = {}, resultCode = {}, resultMessage = {}",
                tradingEntity.getTradingOrderNo(), result.getResultCode(), result.getResultMessage());
        throw new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.format("Antom 下单失败：{} {}",
                result.getResultCode(), result.getResultMessage()));
    }

    private AlipayPaymentSessionRequest buildRequest(Trading tradingEntity) {
        AlipayPaymentSessionRequest request = new AlipayPaymentSessionRequest();
        request.setProductCode(ProductCodeType.CASHIER_PAYMENT);
        request.setProductScene(ProductSceneConstants.CHECKOUT_PAYMENT);
        // 支付请求号用交易单号，回调与查询都靠它定位，保证幂等可查
        request.setPaymentRequestId(String.valueOf(tradingEntity.getTradingOrderNo()));
        Amount paymentAmount = Amount.builder()
                .currency(this.antomPayProperties.getCurrency())
                .value(this.toMinorUnits(tradingEntity.getTradingAmount()))
                .build();
        request.setPaymentAmount(paymentAmount);
        Buyer buyer = new Buyer();
        buyer.setReferenceBuyerId(StrUtil.blankToDefault(
                null == tradingEntity.getPayerId() ? null : String.valueOf(tradingEntity.getPayerId()), "guest"));
        Order order = new Order();
        order.setReferenceOrderId(String.valueOf(tradingEntity.getTradingOrderNo()));
        order.setOrderDescription(StrUtil.blankToDefault(tradingEntity.getMemo(), "itxinfei-housekeeping order"));
        order.setOrderAmount(paymentAmount);
        order.setBuyer(buyer);
        request.setOrder(order);
        request.setPaymentNotifyUrl(this.antomPayProperties.getNotifyUrl());
        // 必填，参数里追加交易单号，方便跳回页展示状态
        request.setPaymentRedirectUrl(this.antomPayProperties.getRedirectUrl()
                + "?tradingOrderNo=" + tradingEntity.getTradingOrderNo());
        return request;
    }

    /**
     * 元 → 最小货币单位（两位小数的币种乘 100）。
     */
    private String toMinorUnits(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).toPlainString();
    }
}
