package com.itxinfei.housekeeping.trade.service;

import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 支付通知
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
public interface NotifyService {


    /**
     * 微信支付通知，官方文档：https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter3_4_5.shtml
     *
     * @param body         微信回调原始报文（验签 + 解密由 WxJava 完成）
     * @param header       微信签名头（Wechatpay-Serial/Nonce/Timestamp/Signature）
     * @param enterpriseId 商户id
     * @throws CommonException 抛出异常，通过异常决定是否响应200
     */
    void wxPayNotify(String body, SignatureHeader header, Long enterpriseId) throws CommonException;

    /**
     * 微信退款结果通知（event_type = REFUND.SUCCESS / REFUND.ABNORMAL / REFUND.CLOSED）。
     * <p>
     * 微信 V3 退款回调的 resource 结构与支付回调不同，必须用 parseRefundNotifyV3Result 解密，
     * 这里按 out_refund_no 幂等更新退款单状态。
     *
     * @param body         微信回调原始报文
     * @param header       微信签名头
     * @param enterpriseId 商户id
     * @throws CommonException 验签失败或退款单不存在时抛出
     */
    void wxRefundNotify(String body, SignatureHeader header, Long enterpriseId) throws CommonException;

    /**
     * 支付宝支付通知，官方文档：https://opendocs.alipay.com/open/194/103296?ref=api
     *
     * @param request      请求对象
     * @param enterpriseId 商户id
     * @throws CommonException 抛出异常，通过异常决定是否响应200
     */
    void aliPayNotify(HttpServletRequest request, Long enterpriseId) throws CommonException;

    /**
     * 线下收款确认（现金/对公转账），由运营在后台确认到账后调用。
     * <p>
     * 与三方回调走同一段落库逻辑：金额校验、状态幂等、MQ 通知订单侧，保证线下单与线上单的下游行为一致。
     *
     * @param productOrderNo 业务订单号（orders.id）
     * @param actualAmount   实收金额，必须与交易单应收金额一致
     * @param operator       确认人（运营账号标识），落 result_json 备查
     * @param memo           备注（如"现金收款""对公转账到账"）
     * @throws CommonException 校验失败或状态不允许时抛出
     */
    void confirmOfflinePay(Long productOrderNo, BigDecimal actualAmount, String operator, String memo) throws CommonException;

    /**
     * 模拟支付回调（MOCK 渠道）。
     * <p>
     * 与三方回调走同一段落库逻辑：先验签（HMAC-SHA256），再校验金额与状态，最后 CAS 置已付款并发 MQ。
     *
     * @param tradingOrderNo 交易单号
     * @param amount         支付金额（元，两位小数字符串）
     * @param enterpriseId   商户标识
     * @param timestamp      下单时生成的时间戳（秒）
     * @param sign           签名
     * @throws CommonException 验签失败、超时、金额不符或状态不允许时抛出
     */
    void mockPayNotify(Long tradingOrderNo, String amount, Long enterpriseId, Long timestamp, String sign) throws CommonException;

    /**
     * Antom 支付异步通知（CKP Hosted，notifyPayment）。
     * <p>
     * 签名校验在 {@code AntomNotifyController} 用 antomPublicKey 完成，这里只负责落库：
     * 按 paymentRequestId（等于交易单号）定位交易单、校验渠道、金额校验、终态幂等。
     *
     * @param paymentRequestId 支付请求号（下单时写入的交易单号）
     * @param paymentId        Antom 支付号，落 transactionId，退款与查询都靠它
     * @param payAmount        实付金额（元）
     * @param resultJson       通知原始报文
     * @param enterpriseId     商户标识
     * @throws CommonException 参数缺失、交易单不存在、渠道不符或状态不允许时抛出
     */
    void antomPayNotify(String paymentRequestId, String paymentId, BigDecimal payAmount, String resultJson, Long enterpriseId) throws CommonException;
}
