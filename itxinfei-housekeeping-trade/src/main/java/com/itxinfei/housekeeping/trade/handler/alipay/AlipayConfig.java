package com.itxinfei.housekeeping.trade.handler.alipay;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.model.domain.PayChannel;
import com.itxinfei.housekeeping.trade.service.PayChannelService;

/**
 * 支付宝支付渠道配置。
 * <p>
 * 2026-11 起由已停更的 alipay-easysdk 2.2.2 迁到官方 alipay-sdk-java（4.40.1097.ALL），
 * 这里负责把 pay_channel 里的一行配置转成官方 SDK 的 {@link AlipayClient}。
 * 每次调用按 enterpriseId 现查库、现建客户端：渠道配置改了不用重启。
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
public class AlipayConfig {

    private static final String FORMAT = "json";

    private static final String CHARSET = "UTF-8";

    private static final String SIGN_TYPE = "RSA2";

    /**
     * 网关后缀：serverUrl = https://{domain}/gateway.do
     * 沙箱域名为 openapi-sandbox.dl.alipaydev.com，正式为 openapi.alipay.com，都走同一规则。
     */
    private static final String GATEWAY_SUFFIX = "/gateway.do";

    /**
     * 构建支付宝客户端。
     *
     * @param enterpriseId 商户ID
     * @return 官方 SDK 客户端
     */
    public static AlipayClient getClient(Long enterpriseId) {
        PayChannel payChannel = getPayChannel(enterpriseId);
        if (StrUtil.hasBlank(payChannel.getAppId(), payChannel.getMerchantPrivateKey(), payChannel.getPublicKey())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.CONFIG_ERROR.getValue());
        }
        return new DefaultAlipayClient(getServerUrl(payChannel.getDomain()), payChannel.getAppId(),
                payChannel.getMerchantPrivateKey(), FORMAT, CHARSET, payChannel.getPublicKey(), SIGN_TYPE);
    }

    /**
     * 取支付宝渠道配置（appId、私钥、支付宝公钥、回调地址都在这上面）。
     *
     * @param enterpriseId 商户ID
     * @return 渠道配置
     */
    public static PayChannel getPayChannel(Long enterpriseId) {
        PayChannelService payChannelService = SpringUtil.getBean(PayChannelService.class);
        PayChannel payChannel = payChannelService.findByEnterpriseId(enterpriseId, TradingConstant.TRADING_CHANNEL_ALI_PAY);
        if (ObjectUtil.isEmpty(payChannel)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.CONFIG_EMPTY.getValue());
        }
        return payChannel;
    }

    /**
     * 由域名拼接网关地址，兼容渠道表里只存域名（不带协议、不带 /gateway.do）的口径。
     *
     * @param domain 渠道域名
     * @return 完整网关地址
     */
    public static String getServerUrl(String domain) {
        String host = StrUtil.trim(domain);
        if (StrUtil.startWithAnyIgnoreCase(host, "http://", "https://")) {
            host = StrUtil.subAfter(host, "://", false);
        }
        if (StrUtil.endWith(host, GATEWAY_SUFFIX)) {
            host = StrUtil.subBefore(host, GATEWAY_SUFFIX, false);
        }
        return "https://" + host + GATEWAY_SUFFIX;
    }
}
