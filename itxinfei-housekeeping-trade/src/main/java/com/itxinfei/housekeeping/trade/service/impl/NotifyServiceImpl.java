package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alipay.api.internal.util.AlipaySignature;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.trade.config.MockPayProperties;
import com.itxinfei.housekeeping.trade.util.MockSign;
import com.itxinfei.housekeeping.rabbitmq.client.RabbitClient;
import com.itxinfei.housekeeping.trade.constant.TradingCacheConstant;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.alipay.AlipayConfig;
import com.itxinfei.housekeeping.trade.model.domain.PayChannel;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.service.IOrderInsuranceService;
import com.itxinfei.housekeeping.trade.service.NotifyService;
import com.itxinfei.housekeeping.trade.service.PayNotifyTaskService;
import com.itxinfei.housekeeping.trade.service.TradingService;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.itxinfei.housekeeping.trade.config.WechatPayServiceFactory;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.service.RefundRecordService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 支付成功的通知处理
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class NotifyServiceImpl implements NotifyService {

    @Resource
    private TradingService tradingService;
    @Resource
    private MockPayProperties mockPayProperties;
    @Resource
    private RedissonClient redissonClient;
    //    @Resource
//    private MQFeign mqFeign;
    @Resource
    private RabbitClient rabbitClient;

    @Resource
    private IOrderInsuranceService orderInsuranceService;

    @Resource
    private WechatPayServiceFactory wechatPayServiceFactory;

    @Resource
    private RefundRecordService refundRecordService;

    @Resource
    private PayNotifyTaskService payNotifyTaskService;

    @Override
    public void wxPayNotify(String body, SignatureHeader header, Long enterpriseId) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(enterpriseId);

        WxPayNotifyV3Result notifyResult;
        try {
            // WxJava 负责验签 + 解密，签名不对或报文被改会抛 WxPayException
            notifyResult = wxPayService.parseOrderNotifyV3Result(body, header);
        } catch (WxPayException e) {
            log.error("微信支付回调验签失败：enterpriseId={}", enterpriseId, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "验签失败");
        }

        // 只处理支付成功通知
        if (ObjectUtil.isNull(notifyResult.getRawData())
                || !StrUtil.equals("TRANSACTION.SUCCESS", notifyResult.getRawData().getEventType())) {
            return;
        }
        WxPayNotifyV3Result.DecryptNotifyResult data = notifyResult.getResult();
        if (ObjectUtil.isNull(data)) {
            return;
        }

        // 交易状态
        String tradeStateFromWX = data.getTradeState();
        /**
         交易状态，枚举值：
         SUCCESS：支付成功
         REFUND：转入退款
         NOTPAY：未支付
         CLOSED：已关闭
         REVOKED：已撤销（付款码支付）
         USERPAYING：用户支付中（付款码支付）
         PAYERROR：支付失败(其他原因，如银行返回失败)
         */
        String tradeStatus = TradingStateEnum.FKZ.getValue();
        if (StrUtil.equalsAny(tradeStateFromWX, TradingConstant.WECHAT_TRADE_CLOSED, TradingConstant.WECHAT_TRADE_REVOKED)) {
            tradeStatus = TradingStateEnum.QXDD.getValue();
            // 支付成功或转入退款的更新为已付款
        } else if (StrUtil.equalsAny(tradeStateFromWX, TradingConstant.WECHAT_TRADE_SUCCESS, TradingConstant.WECHAT_TRADE_REFUND)) {
            tradeStatus = TradingStateEnum.YJS.getValue();
        } else if (StrUtil.equalsAny(tradeStateFromWX, TradingConstant.WECHAT_TRADE_PAYERROR)) {
            tradeStatus = TradingStateEnum.FKSB.getValue();
        }

        // 交易单号
        Long tradingOrderNo = Convert.toLong(data.getOutTradeNo());
        // 微信回调金额单位为分，amount.total 为本次支付金额（GAP-PAY-002：金额校验用，换算为元比对）
        Long payAmountFen = data.getAmount() == null ? null : Convert.toLong(data.getAmount().getTotal());
        BigDecimal payAmount = payAmountFen == null ? null
                : Convert.toBigDecimal(payAmountFen).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        log.info("微信支付通知：tradingOrderNo = {}, payAmount = {}, data = {}", tradingOrderNo, payAmount, data);

        // 更新交易单
        this.updateTrading(tradingOrderNo, data.getTransactionId(), tradeStatus,
                data.getTradeStateDesc(), JSONUtil.toJsonStr(notifyResult.getRawData()), payAmount);
    }

    @Override
    public void wxRefundNotify(String body, SignatureHeader header, Long enterpriseId) throws CommonException {
        WxPayService wxPayService = this.wechatPayServiceFactory.get(enterpriseId);

        WxPayRefundNotifyV3Result notifyResult;
        try {
            // 退款回调的 resource 结构与支付回调不同，必须用退款专用解析
            notifyResult = wxPayService.parseRefundNotifyV3Result(body, header);
        } catch (WxPayException e) {
            log.error("微信退款回调验签失败：enterpriseId={}", enterpriseId, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "退款验签失败");
        }

        WxPayRefundNotifyV3Result.DecryptNotifyResult data = notifyResult.getResult();
        if (ObjectUtil.isNull(data)) {
            return;
        }
        Long refundNo = Convert.toLong(data.getOutRefundNo());
        String refundStatus = data.getRefundStatus();
        // SUCCESS 终态成功；ABNORMAL / CLOSED 视为失败；其余保持处理中
        RefundStatusEnum targetStatus = RefundStatusEnum.SENDING;
        if (StrUtil.equals("SUCCESS", refundStatus)) {
            targetStatus = RefundStatusEnum.SUCCESS;
        } else if (StrUtil.equalsAny(refundStatus, "ABNORMAL", "CLOSED")) {
            targetStatus = RefundStatusEnum.FAIL;
        }
        BigDecimal refundAmount = data.getAmount() == null || data.getAmount().getRefund() == null ? null
                : Convert.toBigDecimal(data.getAmount().getRefund())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        log.info("微信退款回调：refundNo={}, refundId={}, status={}, refundAmount={}",
                refundNo, data.getRefundId(), refundStatus, refundAmount);

        boolean handled = this.refundRecordService.updateRefundStatusByNotify(refundNo, targetStatus,
                data.getRefundId(), JSONUtil.toJsonStr(data));
        if (!handled) {
            // 退款单不存在：多半是本地还没落库，抛异常让微信重试，避免漏单
            log.error("微信退款回调未找到退款单：refundNo={}, refundStatus={}", refundNo, refundStatus);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "退款单不存在");
        }
    }

    @Override
    public void mockPayNotify(Long tradingOrderNo, String amount, Long enterpriseId, Long timestamp, String sign) throws CommonException {
        if (ObjectUtil.isNull(tradingOrderNo) || StrUtil.isBlank(amount) || ObjectUtil.isNull(enterpriseId)
                || ObjectUtil.isNull(timestamp) || StrUtil.isBlank(sign)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "模拟支付回调参数不完整");
        }
        Trading trading = this.tradingService.findTradByTradingOrderNo(tradingOrderNo);
        if (ObjectUtil.isNull(trading)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "交易单不存在");
        }
        if (ObjectUtil.notEqual(PayChannelEnum.MOCK.name(), trading.getTradingChannel())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "非模拟支付交易单，拒绝回调");
        }
        // 验签：与三方 SDK 验签等价的分支，签名错直接拒绝
        if (!MockSign.verify(tradingOrderNo, amount, enterpriseId, timestamp,
                this.mockPayProperties.getSecret(), sign)) {
            log.error("模拟支付回调验签失败：tradingOrderNo={}, amount={}, enterpriseId={}", tradingOrderNo, amount, enterpriseId);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "签名校验失败");
        }
        // 有效期：收银台链接过期后不再受理
        long now = Instant.now().getEpochSecond();
        if (Math.abs(now - timestamp) > this.mockPayProperties.getExpireSeconds()) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "支付链接已过期");
        }
        BigDecimal payAmount;
        try {
            payAmount = new BigDecimal(amount);
        } catch (NumberFormatException e) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "支付金额格式错误");
        }
        // 幂等：已付款重复回调直接忽略
        if (ObjectUtil.equal(TradingStateEnum.YJS, trading.getTradingState())) {
            log.info("模拟支付交易单 {} 已是已付款，忽略重复回调", tradingOrderNo);
            return;
        }
        if (ObjectUtil.notEqual(TradingStateEnum.FKZ, trading.getTradingState())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "交易单当前状态不允许支付");
        }
        if (payAmount.compareTo(trading.getTradingAmount()) != 0) {
            log.error("模拟支付金额不符：交易单 {} 应收={}, 实收={}", tradingOrderNo, trading.getTradingAmount(), payAmount);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    StrUtil.format("支付金额 {} 与应收金额 {} 不一致", payAmount, trading.getTradingAmount()));
        }
        log.info("模拟支付回调成功：tradingOrderNo={}, amount={}", tradingOrderNo, payAmount);
        this.updateTrading(tradingOrderNo, "mock-" + tradingOrderNo, TradingStateEnum.YJS.getValue(),
                "模拟支付成功", StrUtil.format("{\"channel\":\"MOCK\",\"amount\":{}}", payAmount.toPlainString()),
                payAmount);
    }

    @Override
    public void antomPayNotify(String paymentRequestId, String paymentId, BigDecimal payAmount,
                               String resultJson, Long enterpriseId) throws CommonException {
        if (StrUtil.isBlank(paymentRequestId) || StrUtil.isBlank(paymentId)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom 通知缺少 paymentRequestId 或 paymentId");
        }
        Long tradingOrderNo;
        try {
            tradingOrderNo = Long.parseLong(paymentRequestId);
        } catch (NumberFormatException e) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom paymentRequestId 不是本项目交易单号");
        }
        Trading trading = this.tradingService.findTradByTradingOrderNo(tradingOrderNo);
        if (ObjectUtil.isNull(trading)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "交易单不存在");
        }
        if (ObjectUtil.notEqual(PayChannelEnum.ANTOM.name(), trading.getTradingChannel())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "非 Antom 交易单，拒绝通知");
        }
        if (ObjectUtil.isNotNull(enterpriseId) && ObjectUtil.notEqual(enterpriseId, trading.getEnterpriseId())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "Antom 通知商户标识与交易单不一致");
        }
        log.info("Antom 支付通知：tradingOrderNo = {}, paymentId = {}, amount = {}", tradingOrderNo, paymentId, payAmount);
        this.updateTrading(tradingOrderNo, paymentId, TradingStateEnum.YJS.getValue(),
                "Antom 支付成功", resultJson, payAmount);
    }

    /**
     * 交易状态解析：兼容枚举名（YJS）与中文名（已付款）两种写法。
     * <p>
     * 回调分支里传的是 {@link TradingStateEnum#getValue()}（中文），历史实现直接 valueOf 会抛
     * IllegalArgumentException 导致回调全部失败；这里统一收敛，避免线上回调被误判为"处理业务失败"。
     *
     * @param raw 状态标识
     * @return 状态枚举
     */
    private TradingStateEnum parseState(String raw) {
        for (TradingStateEnum state : TradingStateEnum.values()) {
            if (StrUtil.equals(state.name(), raw) || StrUtil.equals(state.getValue(), raw)) {
                return state;
            }
        }
        throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "未知的交易状态：" + raw);
    }

    @Override
    public void confirmOfflinePay(Long productOrderNo, BigDecimal actualAmount, String operator, String memo) throws CommonException {
        if (ObjectUtil.isNull(productOrderNo) || ObjectUtil.isNull(actualAmount)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "订单号或实收金额为空");
        }
        List<Trading> tradingList = this.tradingService.queryByProductOrder(TradingConstant.PRODUCT_APP_ID_ORDERS, productOrderNo);
        Trading offlineTrading = tradingList.stream()
                .filter(v -> ObjectUtil.equal(PayChannelEnum.OFFLINE.name(), v.getTradingChannel()))
                .findFirst()
                .orElse(null);
        if (ObjectUtil.isNull(offlineTrading)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "该订单没有线下收款交易单");
        }
        // 幂等：已确认过收款直接返回，重复点击不重复发 MQ
        if (ObjectUtil.equal(TradingStateEnum.YJS, offlineTrading.getTradingState())) {
            log.info("线下收款交易单 {} 已是已付款，忽略重复确认", offlineTrading.getTradingOrderNo());
            return;
        }
        if (ObjectUtil.notEqual(TradingStateEnum.FKZ, offlineTrading.getTradingState())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "交易单当前状态不允许确认收款");
        }
        // 整单全额：实收与应收不一致时不置成功，避免"少收当全收"，差额应走改价/退款流程
        if (actualAmount.compareTo(offlineTrading.getTradingAmount()) != 0) {
            log.error("线下收款金额不符：订单号={}, 应收={}, 实收={}", productOrderNo,
                    offlineTrading.getTradingAmount(), actualAmount);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    StrUtil.format("实收金额 {} 与应收金额 {} 不一致", actualAmount, offlineTrading.getTradingAmount()));
        }
        Map<String, Object> confirmData = new HashMap<>(8);
        confirmData.put("channel", PayChannelEnum.OFFLINE.name());
        confirmData.put("productOrderNo", productOrderNo);
        confirmData.put("actualAmount", actualAmount);
        confirmData.put("operator", operator);
        confirmData.put("memo", memo);
        log.info("线下收款确认：订单号={}, 交易单号={}, 实收={}, 操作人={}", productOrderNo,
                offlineTrading.getTradingOrderNo(), actualAmount, operator);
        this.updateTrading(offlineTrading.getTradingOrderNo(),
                "offline-" + offlineTrading.getTradingOrderNo(),
                TradingStateEnum.YJS.getValue(),
                StrUtil.blankToDefault(memo, "线下收款确认"),
                JSONUtil.toJsonStr(confirmData),
                actualAmount);
    }

    /**
     * 更新交易单并下发交易状态消息。
     * <p>
     * GAP-PAY-002 加固：
     * 1. 按交易单号加分布式锁，串行化并发回调；
     * 2. 终态幂等：交易单已处于已付款(YJS)时，重复成功回调直接返回，不重复落库、不重复发 MQ；
     * 3. 金额校验：支付成功回调金额与交易单应付金额比对，不符则拦截并告警，不置成功；
     * 4. 仅状态发生变化时才下发 MQ，避免相同状态重复通知订单侧。
     *
     * @param tradingOrderNo 交易单号
     * @param transactionId  第三方交易号
     * @param tradeStatus    回调解析出的交易状态（枚举名）
     * @param resultMsg      回调提示信息
     * @param resultJson     回调原始报文
     * @param payAmount     回调支付金额（元）；无法解析时为 null，不参与金额比对
     */
    private void updateTrading(Long tradingOrderNo, String transactionId, String tradeStatus,
                               String resultMsg, String resultJson, BigDecimal payAmount) {
        RLock lock = redissonClient.getFairLock(TradingCacheConstant.NOTIFY_PAY + tradingOrderNo);
        try {
            if (!lock.tryLock(TradingCacheConstant.REDIS_WAIT_TIME, TimeUnit.SECONDS)) {
                throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "支付回调处理繁忙，请稍后重试");
            }
            Trading trading = this.tradingService.findTradByTradingOrderNo(tradingOrderNo);
            if (trading == null) {
                log.error("支付回调交易单不存在：tradingOrderNo={}", tradingOrderNo);
                throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "交易单不存在");
            }

            TradingStateEnum targetState = this.parseState(tradeStatus);
            TradingStateEnum currentState = trading.getTradingState();

            // 终态幂等：已是已付款，重复成功回调直接忽略，不重复处理
            if (ObjectUtil.equal(currentState, TradingStateEnum.YJS)
                    && ObjectUtil.equal(targetState, TradingStateEnum.YJS)) {
                log.info("交易单 {} 已是已付款，忽略重复成功回调", tradingOrderNo);
                return;
            }

            // 金额校验：仅对支付成功状态比对；金额可解析且与应付不符时拦截
            if (ObjectUtil.equal(targetState, TradingStateEnum.YJS)
                    && payAmount != null && trading.getTradingAmount() != null) {
                int compare = payAmount.compareTo(trading.getTradingAmount());
                if (compare != 0) {
                    log.error("支付回调金额不符：tradingOrderNo={}, 应付={}, 回调={}, 报文={}",
                            tradingOrderNo, trading.getTradingAmount(), payAmount, resultJson);
                    throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "支付回调金额与订单金额不符");
                }
            }

            // 状态未发生变化：不下发 MQ，仅补充回调信息
            boolean stateChanged = !ObjectUtil.equal(currentState, targetState);
            trading.setTradingState(targetState);
            //清空二维码数据
            trading.setQrCode("");
            trading.setTransactionId(transactionId);
            trading.setResultMsg(resultMsg);
            trading.setResultJson(resultJson);
            this.tradingService.saveOrUpdate(trading);

            // 保险随单：上门维修订单支付成功即登记保障，失败不影响支付回调（需求文档 26 §3.3）
            if (ObjectUtil.equal(targetState, TradingStateEnum.YJS)
                    && TradingConstant.PRODUCT_APP_ID_ORDERS.equals(trading.getProductAppId())) {
                try {
                    orderInsuranceService.registerOnPaid(trading.getProductOrderNo(), trading.getTradingOrderNo());
                } catch (Exception e) {
                    log.error("登记订单保障失败，留待重试任务：tradingOrderNo={}", tradingOrderNo, e);
                }
            }

            if (!stateChanged) {
                log.info("交易单 {} 状态未变化（{}），重复回调不下发 MQ", tradingOrderNo, targetState);
                return;
            }

            // 发消息通知其他系统（状态码取交易单实际状态，取消/失败/成功等如实透传，由订单侧按状态分流）
            TradeStatusMsg tradeStatusMsg = TradeStatusMsg.builder()
                    .tradingOrderNo(trading.getTradingOrderNo())
                    .productOrderNo(trading.getProductOrderNo())
                    .productAppId(trading.getProductAppId())
                    .transactionId(trading.getTransactionId())
                    .tradingChannel(trading.getTradingChannel())
                    .statusCode(trading.getTradingState().getCode())
                    .statusName(trading.getTradingState().name())
                    .info(trading.getMemo())//备注信息
                    .build();

            String msg = JSONUtil.toJsonStr(Collections.singletonList(tradeStatusMsg));
            rabbitClient.sendMsg(MqConstants.Exchanges.TRADE, MqConstants.RoutingKeys.TRADE_UPDATE_STATUS, msg);

            // 外部项目（不在 MQ 体系内）走 HTTP 回调，登记 pay_notify_task 由任务重试
            if (ObjectUtil.equal(targetState, TradingStateEnum.YJS)) {
                try {
                    this.payNotifyTaskService.createPaySuccessTask(trading);
                } catch (Exception e) {
                    log.error("创建业务回调任务失败：tradingOrderNo={}", tradingOrderNo, e);
                }
            }
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("处理支付回调异常: tradingOrderNo={}", tradingOrderNo, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "处理业务失败");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public void aliPayNotify(HttpServletRequest request, Long enterpriseId) throws CommonException {
        //获取参数
        Map<String, String[]> parameterMap = request.getParameterMap();
        Map<String, String> param = new HashMap<>();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            param.put(entry.getKey(), StrUtil.join(",", entry.getValue()));
        }

        String tradeStatusFromAli = param.get("trade_status");
        String tradeStatus = TradingStateEnum.FKZ.getValue();
        if (StrUtil.equals(TradingConstant.ALI_TRADE_CLOSED, tradeStatusFromAli)) {
            //支付取消：TRADE_CLOSED（未付款交易超时关闭，或支付完成后全额退款）
            tradeStatus = TradingStateEnum.QXDD.getValue();
        } else if (StrUtil.equalsAny(tradeStatusFromAli, TradingConstant.ALI_TRADE_SUCCESS, TradingConstant.ALI_TRADE_FINISHED)) {
            // TRADE_SUCCESS（交易支付成功）
            // TRADE_FINISHED（交易结束，不可退款）
            tradeStatus = TradingStateEnum.YJS.getValue();
        }

        //验签：用渠道配置里的支付宝公钥校验回调。rsaCheckV2 会剔除 sign、sign_type 后按参数排序校验，
        //与支付宝异步通知的签名口径一致（迁移前 EasySDK 的 verifyNotify 内部也是这套）。
        PayChannel payChannel = AlipayConfig.getPayChannel(enterpriseId);
        boolean verifyResult;
        try {
            verifyResult = AlipaySignature.rsaCheckV2(param, payChannel.getPublicKey(), "UTF-8", "RSA2");
        } catch (Exception e) {
            log.error("支付宝回调验签异常：enterpriseId = {}", enterpriseId, e);
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "验签失败");
        }
        if (!verifyResult) {
            log.error("支付宝回调验签未通过：enterpriseId = {}, out_trade_no = {}",
                    enterpriseId, param.get("out_trade_no"));
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "验签失败");
        }

        //获取交易单号
        Long tradingOrderNo = Convert.toLong(param.get("out_trade_no"));
        String transactionId = param.get("trade_no");
        //支付宝回调金额单位为元（GAP-PAY-002：金额校验用）
        BigDecimal payAmount = Convert.toBigDecimal(param.get("total_amount"));
        //更新交易单
        this.updateTrading(tradingOrderNo, transactionId, tradeStatus, "", JSONUtil.toJsonStr(param), payAmount);
    }
}
