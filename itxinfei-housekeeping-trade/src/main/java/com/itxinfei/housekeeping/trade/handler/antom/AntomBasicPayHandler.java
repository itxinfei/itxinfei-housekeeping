package com.itxinfei.housekeeping.trade.handler.antom;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.global.api.AlipayClient;
import com.alipay.global.api.exception.AlipayApiException;
import com.alipay.global.api.model.Result;
import com.alipay.global.api.model.ResultStatusType;
import com.alipay.global.api.model.ams.Amount;
import com.alipay.global.api.model.ams.TransactionStatusType;
import com.alipay.global.api.request.ams.pay.AlipayInquiryRefundRequest;
import com.alipay.global.api.request.ams.pay.AlipayPayCancelRequest;
import com.alipay.global.api.request.ams.pay.AlipayPayQueryRequest;
import com.alipay.global.api.request.ams.pay.AlipayRefundRequest;
import com.alipay.global.api.response.ams.pay.AlipayInquiryRefundResponse;
import com.alipay.global.api.response.ams.pay.AlipayPayCancelResponse;
import com.alipay.global.api.response.ams.pay.AlipayPayQueryResponse;
import com.alipay.global.api.response.ams.pay.AlipayRefundResponse;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.config.AntomApiLogger;
import com.itxinfei.housekeeping.trade.config.AntomPayProperties;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.service.TradingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Antom 基础支付能力：查询、撤销、退款、退款查询。
 * <p>
 * 状态判定以 Antom 的 TransactionStatusType 为准：
 * SUCCESS → 已付款；FAIL / CANCELLED → 关单；PROCESSING / PENDING 为非终态，返回 false 交由调度继续轮询。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("antomBasicPayHandler")
@PayChannel(type = PayChannelEnum.ANTOM)
public class AntomBasicPayHandler implements BasicPayHandler {

    @Resource
    private AntomPayProperties antomPayProperties;

    @Resource
    private AntomApiLogger antomApiLogger;

    @Resource
    private TradingService tradingService;

    @Autowired(required = false)
    @Qualifier("antomAlipayClient")
    private AlipayClient antomAlipayClient;

    @Override
    public Boolean queryTrading(Trading trading) throws CommonException {
        AlipayClient client = this.requireClient();
        AlipayPayQueryRequest request = new AlipayPayQueryRequest();
        request.setPaymentRequestId(String.valueOf(trading.getTradingOrderNo()));
        this.antomApiLogger.request("inquiryPayment", JSONUtil.toJsonStr(request));
        AlipayPayQueryResponse response;
        try {
            response = client.execute(request);
        } catch (AlipayApiException e) {
            log.error("Antom 支付查询失败：tradingOrderNo = {}", trading.getTradingOrderNo(), e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_QUERY_FAIL.getValue());
        }
        this.antomApiLogger.response("inquiryPayment", JSONUtil.toJsonStr(response));
        if (response == null || response.getResult() == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom 查询无结果");
        }
        trading.setTransactionId(response.getPaymentId());
        trading.setResultCode(response.getPaymentResultCode());
        trading.setResultMsg(response.getPaymentResultMessage());
        trading.setResultJson(JSONUtil.toJsonStr(response));
        Result result = response.getResult();
        if (ResultStatusType.S != result.getResultStatus()) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.format("Antom 查询失败：{} {}",
                    result.getResultCode(), result.getResultMessage()));
        }
        TransactionStatusType status = response.getPaymentStatus();
        if (TransactionStatusType.SUCCESS == status) {
            trading.setTradingState(TradingStateEnum.YJS);
            return true;
        }
        if (TransactionStatusType.FAIL == status || TransactionStatusType.CANCELLED == status) {
            trading.setTradingState(TradingStateEnum.QXDD);
            return true;
        }
        // PROCESSING / PENDING：非终态，等异步通知或下次轮询
        return false;
    }

    @Override
    public Boolean closeTrading(Trading trading) throws CommonException {
        AlipayClient client = this.requireClient();
        AlipayPayCancelRequest request = new AlipayPayCancelRequest();
        request.setPaymentRequestId(String.valueOf(trading.getTradingOrderNo()));
        this.antomApiLogger.request("cancelPayment", JSONUtil.toJsonStr(request));
        AlipayPayCancelResponse response;
        try {
            response = client.execute(request);
        } catch (AlipayApiException e) {
            log.error("Antom 关单失败：tradingOrderNo = {}", trading.getTradingOrderNo(), e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.CLOSE_FAIL.getValue());
        }
        this.antomApiLogger.response("cancelPayment", JSONUtil.toJsonStr(response));
        if (response != null && response.getResult() != null
                && ResultStatusType.S == response.getResult().getResultStatus()) {
            trading.setTradingState(TradingStateEnum.QXDD);
            return true;
        }
        return false;
    }

    @Override
    public Boolean refundTrading(RefundRecord refundRecord) throws CommonException {
        AlipayClient client = this.requireClient();
        // Antom 退款按 paymentId 定位原支付，不能用商户交易单号，需先取到支付成功时记录的 transactionId
        Trading trading = this.tradingService.findTradByTradingOrderNo(refundRecord.getTradingOrderNo());
        String paymentId = null == trading ? null : trading.getTransactionId();
        if (StrUtil.isBlank(paymentId)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    "缺少 Antom paymentId：原交易未完成支付或未执行过支付查询，无法发起退款");
        }
        AlipayRefundRequest request = new AlipayRefundRequest();
        request.setPaymentId(paymentId);
        request.setRefundRequestId(String.valueOf(refundRecord.getRefundNo()));
        request.setRefundAmount(Amount.builder()
                .currency(this.antomPayProperties.getCurrency())
                .value(this.toMinorUnits(refundRecord.getRefundAmount()))
                .build());
        request.setRefundReason(StrUtil.blankToDefault(refundRecord.getMemo(), "itxinfei-housekeeping refund"));
        this.antomApiLogger.request("refund", JSONUtil.toJsonStr(request));
        AlipayRefundResponse response;
        try {
            response = client.execute(request);
        } catch (AlipayApiException e) {
            log.error("Antom 退款失败：refundNo = {}", refundRecord.getRefundNo(), e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
        }
        this.antomApiLogger.response("refund", JSONUtil.toJsonStr(response));
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(response));
        if (response == null || response.getResult() == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
        }
        Result result = response.getResult();
        if (ResultStatusType.S == result.getResultStatus()) {
            refundRecord.setRefundId(response.getRefundId());
            // 受理成功即推进到成功，终态以 queryRefundTrading 校准
            refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
            return true;
        }
        // Antom 退款是异步受理：首次返回 REFUND_IN_PROCESS（resultStatus=U）并带 refundId，
        // 这属于"已提交"而不是失败，必须落 refundId 并置退款中，交给 refundJob 轮询终态；
        // 早期实现直接抛异常会把已受理的退款单当成失败，而且事务回滚连 refundId 都存不下来
        if ("REFUND_IN_PROCESS".equals(result.getResultCode())
                || "PROCESSING".equals(result.getResultCode())
                || ResultStatusType.U == result.getResultStatus()) {
            refundRecord.setRefundId(response.getRefundId());
            refundRecord.setRefundStatus(RefundStatusEnum.SENDING);
            return true;
        }
        refundRecord.setRefundCode(result.getResultCode());
        throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
    }

    @Override
    public Boolean queryRefundTrading(RefundRecord refundRecord) throws CommonException {
        AlipayClient client = this.requireClient();
        AlipayInquiryRefundRequest request = new AlipayInquiryRefundRequest();
        request.setRefundRequestId(String.valueOf(refundRecord.getRefundNo()));
        if (StrUtil.isNotBlank(refundRecord.getRefundId())) {
            request.setRefundId(refundRecord.getRefundId());
        }
        this.antomApiLogger.request("inquiryRefund", JSONUtil.toJsonStr(request));
        AlipayInquiryRefundResponse response;
        try {
            response = client.execute(request);
        } catch (AlipayApiException e) {
            log.error("Antom 退款查询失败：refundNo = {}", refundRecord.getRefundNo(), e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.NATIVE_REFUND_FAIL.getValue());
        }
        this.antomApiLogger.response("inquiryRefund", JSONUtil.toJsonStr(response));
        if (response == null || response.getResult() == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom 退款查询无结果");
        }
        refundRecord.setRefundMsg(JSONUtil.toJsonStr(response));
        refundRecord.setRefundId(StrUtil.blankToDefault(response.getRefundId(), refundRecord.getRefundId()));
        TransactionStatusType status = response.getRefundStatus();
        if (TransactionStatusType.SUCCESS == status) {
            refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
            return true;
        }
        if (TransactionStatusType.FAIL == status) {
            refundRecord.setRefundStatus(RefundStatusEnum.FAIL);
            return true;
        }
        // PROCESSING 等非终态：保持不变，继续等
        return false;
    }

    private AlipayClient requireClient() {
        if (this.antomAlipayClient == null) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    "ANTOM 渠道未配置：缺少 xinfei.antom.client-id / merchant-private-key / antom-public-key");
        }
        return this.antomAlipayClient;
    }

    private String toMinorUnits(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).toPlainString();
    }
}
