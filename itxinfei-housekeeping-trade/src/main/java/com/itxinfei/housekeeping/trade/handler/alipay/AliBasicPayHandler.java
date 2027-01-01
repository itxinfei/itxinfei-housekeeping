package com.itxinfei.housekeeping.trade.handler.alipay;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.request.AlipayTradeFastpayRefundQueryRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeCloseResponse;
import com.alipay.api.response.AlipayTradeFastpayRefundQueryResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付宝基础支付功能的实现。
 * <p>
 * 迁移说明：原 EasySDK 的 {@code Factory.Payment.Common()} 门面换成官方 SDK 的
 * 请求对象 + {@link AlipayClient#execute}，业务判定（终态、金额、异常码）保持原口径。
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
@Slf4j
@Component("aliBasicPayHandler")
@PayChannel(type = PayChannelEnum.ALI_PAY)
public class AliBasicPayHandler implements BasicPayHandler {

    /**
     * 支付宝退款成功状态值（alipay.trade.fastpay.refund.query 返回）。
     */
    private static final String REFUND_SUCCESS = "REFUND_SUCCESS";

    @Override
    public Boolean queryTrading(Trading trading) throws CommonException {
        AlipayClient client = AlipayConfig.getClient(trading.getEnterpriseId());
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        request.setBizContent(JSONUtil.createObj()
                .set("out_trade_no", Convert.toStr(trading.getTradingOrderNo()))
                .toString());

        AlipayTradeQueryResponse response;
        try {
            response = client.execute(request);
        } catch (Exception e) {
            log.error("查询支付宝统一下单失败：trading = {}", trading, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_QUERY_FAIL.getValue());
        }

        //修改交易单状态
        trading.setTransactionId(response.getTradeNo());
        trading.setResultCode(response.getSubCode());
        trading.setResultMsg(response.getSubMsg());
        trading.setResultJson(JSONUtil.toJsonStr(response));

        if (!response.isSuccess()) {
            log.error("支付宝查询返回失败：tradingOrderNo = {}, code = {}, subCode = {}, subMsg = {}",
                    trading.getTradingOrderNo(), response.getCode(), response.getSubCode(), response.getSubMsg());
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_QUERY_FAIL.getValue());
        }
        String tradeStatus = response.getTradeStatus();
        if (StrUtil.equals(TradingConstant.ALI_TRADE_CLOSED, tradeStatus)) {
            //支付取消：TRADE_CLOSED（未付款交易超时关闭，或支付完成后全额退款）
            trading.setTradingState(TradingStateEnum.QXDD);
        } else if (StrUtil.equalsAny(tradeStatus, TradingConstant.ALI_TRADE_SUCCESS, TradingConstant.ALI_TRADE_FINISHED)) {
            // TRADE_SUCCESS（交易支付成功）
            // TRADE_FINISHED（交易结束，不可退款）
            trading.setTradingState(TradingStateEnum.YJS);
        } else {
            //非最终状态不处理，当前交易状态：WAIT_BUYER_PAY（交易创建，等待买家付款）不处理
            return false;
        }
        return true;
    }

    @Override
    public Boolean closeTrading(Trading trading) throws CommonException {
        AlipayClient client = AlipayConfig.getClient(trading.getEnterpriseId());
        AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
        request.setBizContent(JSONUtil.createObj()
                .set("out_trade_no", Convert.toStr(trading.getTradingOrderNo()))
                .toString());
        try {
            AlipayTradeCloseResponse response = client.execute(request);
            if (response.isSuccess()) {
                trading.setTradingState(TradingStateEnum.QXDD);
                return true;
            }
            log.info("支付宝关单未受理：tradingOrderNo = {}, subCode = {}",
                    trading.getTradingOrderNo(), response.getSubCode());
            return false;
        } catch (Exception e) {
            log.error("支付宝关单失败：trading = {}", trading, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.CLOSE_FAIL.getValue());
        }
    }

    @Override
    public Boolean refundTrading(RefundRecord refundRecord) throws CommonException {
        AlipayClient client = AlipayConfig.getClient(refundRecord.getEnterpriseId());
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        request.setBizContent(JSONUtil.createObj()
                .set("out_trade_no", Convert.toStr(refundRecord.getTradingOrderNo()))
                .set("refund_amount", Convert.toStr(refundRecord.getRefundAmount()))
                //退款请求号：同一个 out_request_no 重复提交，支付宝按幂等处理
                .set("out_request_no", Convert.toStr(refundRecord.getRefundNo()))
                .toString());

        AlipayTradeRefundResponse response;
        try {
            response = client.execute(request);
        } catch (Exception e) {
            log.error("调用支付宝退款接口出错：refundRecord = {}", refundRecord, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
        }
        refundRecord.setRefundId(null);
        refundRecord.setRefundCode(response.getSubCode());
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(response));
        if (response.isSuccess()) {
            refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
            return true;
        }
        log.error("支付宝退款未受理：refundNo = {}, code = {}, subCode = {}, subMsg = {}",
                refundRecord.getRefundNo(), response.getCode(), response.getSubCode(), response.getSubMsg());
        throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
    }

    @Override
    public Boolean queryRefundTrading(RefundRecord refundRecord) throws CommonException {
        AlipayClient client = AlipayConfig.getClient(refundRecord.getEnterpriseId());
        AlipayTradeFastpayRefundQueryRequest request = new AlipayTradeFastpayRefundQueryRequest();
        request.setBizContent(JSONUtil.createObj()
                .set("out_trade_no", Convert.toStr(refundRecord.getTradingOrderNo()))
                .set("out_request_no", Convert.toStr(refundRecord.getRefundNo()))
                .toString());

        AlipayTradeFastpayRefundQueryResponse response;
        try {
            response = client.execute(request);
        } catch (Exception e) {
            log.error("调用支付宝查询退款接口出错：refundRecord = {}", refundRecord, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_QUERY_REFUND_FAIL.getValue());
        }
        refundRecord.setRefundCode(response.getSubCode());
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(response));
        if (!response.isSuccess()) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_QUERY_REFUND_FAIL.getValue());
        }
        refundRecord.setRefundId(response.getOutRequestNo());
        // 接口调通不等于退款到账：只有 REFUND_SUCCESS 才算终态，
        // 处理中的状态返回 false 让调度继续轮询，避免"受理当成功"
        if (StrUtil.equals(REFUND_SUCCESS, response.getRefundStatus())) {
            refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
            return true;
        }
        log.info("支付宝退款处理中：refundNo = {}, refundStatus = {}", refundRecord.getRefundNo(),
                response.getRefundStatus());
        return false;
    }
}
