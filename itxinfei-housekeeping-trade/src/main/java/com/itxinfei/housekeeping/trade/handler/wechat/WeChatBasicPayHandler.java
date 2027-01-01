package com.itxinfei.housekeeping.trade.handler.wechat;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.config.WechatPayServiceFactory;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 微信基础支付功能的实现，基于 WxJava 的 V3 查单 / 关单 / 退款 / 退款查询接口。
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
@Slf4j
@Component("weChatBasicPayHandler")
@PayChannel(type = PayChannelEnum.WECHAT_PAY)
public class WeChatBasicPayHandler implements BasicPayHandler {

    @Resource
    private WechatPayServiceFactory wechatPayServiceFactory;

    @Override
    public Boolean queryTrading(Trading trading) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(trading.getEnterpriseId());

        WxPayOrderQueryV3Result result;
        try {
            // transaction_id 置空，按商户订单号（out_trade_no = 交易单号）查
            result = wxPayService.queryOrderV3(null, Convert.toStr(trading.getTradingOrderNo()));
        } catch (WxPayException e) {
            log.error("微信查单失败：tradingOrderNo={}", trading.getTradingOrderNo(), e);
            throw WechatPayServiceFactory.toBizException("微信查单", e,
                    TradingEnum.NATIVE_QUERY_FAIL.getValue());
        }

        String tradeState = result.getTradeState();
        // 已关闭或已撤单的更新状态为取消订单
        if (StrUtil.equalsAny(tradeState, TradingConstant.WECHAT_TRADE_CLOSED, TradingConstant.WECHAT_TRADE_REVOKED)) {
            trading.setTradingState(TradingStateEnum.QXDD);
            // 支付成功或转入退款的更新为已付款
        } else if (StrUtil.equalsAny(tradeState, TradingConstant.WECHAT_TRADE_SUCCESS, TradingConstant.WECHAT_TRADE_REFUND)) {
            trading.setTradingState(TradingStateEnum.YJS);
        } else if (StrUtil.equalsAny(tradeState, TradingConstant.WECHAT_TRADE_PAYERROR)) {
            trading.setTradingState(TradingStateEnum.FKSB);
        } else {
            // 非最终状态不处理
            return false;
        }
        trading.setTransactionId(result.getTransactionId());
        trading.setResultCode(tradeState);
        trading.setResultMsg(result.getTradeStateDesc());
        trading.setResultJson(JSONUtil.toJsonStr(result));
        return true;
    }

    @Override
    public Boolean closeTrading(Trading trading) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(trading.getEnterpriseId());
        try {
            // V3 关单成功返回 204，无响应体；失败抛 WxPayException
            wxPayService.closeOrderV3(Convert.toStr(trading.getTradingOrderNo()));
            trading.setTradingState(TradingStateEnum.QXDD);
            return true;
        } catch (WxPayException e) {
            log.error("微信关单失败：tradingOrderNo={}", trading.getTradingOrderNo(), e);
            throw WechatPayServiceFactory.toBizException("微信关单", e, TradingEnum.CLOSE_FAIL.getValue());
        }
    }

    @Override
    public Boolean refundTrading(RefundRecord refundRecord) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(refundRecord.getEnterpriseId());

        WxPayRefundV3Request request = new WxPayRefundV3Request();
        request.setOutRefundNo(Convert.toStr(refundRecord.getRefundNo()));
        request.setOutTradeNo(Convert.toStr(refundRecord.getTradingOrderNo()));
        request.setReason("上门维修服务退款");
        WxPayRefundV3Request.Amount amount = new WxPayRefundV3Request.Amount();
        // 金额单位：分
        amount.setRefund(Convert.toInt(NumberUtil.mul(refundRecord.getRefundAmount(), 100)));
        amount.setTotal(Convert.toInt(NumberUtil.mul(refundRecord.getTotal(), 100)));
        amount.setCurrency("CNY");
        request.setAmount(amount);

        WxPayRefundV3Result result;
        try {
            result = wxPayService.refundV3(request);
        } catch (WxPayException e) {
            log.error("微信退款失败：refundNo={}, tradingOrderNo={}",
                    refundRecord.getRefundNo(), refundRecord.getTradingOrderNo(), e);
            throw WechatPayServiceFactory.toBizException("微信退款", e,
                    TradingEnum.NATIVE_REFUND_FAIL.getValue());
        }

        refundRecord.setRefundCode(Convert.toStr(result.getStatus()));
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(result));
        refundRecord.setRefundId(result.getRefundId());
        this.fillRefundStatus(refundRecord, result.getStatus());
        return true;
    }

    @Override
    public Boolean queryRefundTrading(RefundRecord refundRecord) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(refundRecord.getEnterpriseId());

        WxPayRefundQueryV3Result result;
        try {
            result = wxPayService.refundQueryV3(Convert.toStr(refundRecord.getRefundNo()));
        } catch (WxPayException e) {
            log.error("微信退款查询失败：refundNo={}", refundRecord.getRefundNo(), e);
            throw WechatPayServiceFactory.toBizException("微信退款查询", e,
                    TradingEnum.NATIVE_QUERY_REFUND_FAIL.getValue());
        }

        refundRecord.setRefundCode(Convert.toStr(result.getStatus()));
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(result));
        refundRecord.setRefundId(result.getRefundId());
        this.fillRefundStatus(refundRecord, result.getStatus());
        return true;
    }

    /**
     * 微信退款状态映射：PROCESSING 视为已发起，SUCCESS 终态成功，其余（CLOSED/ABNORMAL）判失败。
     */
    private void fillRefundStatus(RefundRecord refundRecord, String status) {
        if (StrUtil.equals(status, TradingConstant.WECHAT_REFUND_PROCESSING)) {
            refundRecord.setRefundStatus(RefundStatusEnum.SENDING);
        } else if (StrUtil.equals(status, TradingConstant.WECHAT_REFUND_SUCCESS)) {
            refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
        } else {
            refundRecord.setRefundStatus(RefundStatusEnum.FAIL);
        }
    }
}
