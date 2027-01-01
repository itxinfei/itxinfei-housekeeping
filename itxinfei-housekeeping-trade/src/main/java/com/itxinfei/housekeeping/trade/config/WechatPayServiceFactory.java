package com.itxinfei.housekeeping.trade.config;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.constant.TradingConstant;
import com.itxinfei.housekeeping.trade.enums.TradingEnum;
import com.itxinfei.housekeeping.trade.model.domain.PayChannel;
import com.itxinfei.housekeeping.trade.service.PayChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 微信支付 WxPayService 工厂。
 * <p>
 * 本项目是多商户（按 enterpriseId 查 pay_channel 取私钥/证书序列号的模式），
 * WxJava 的 spring-boot-starter 只适合单商户全量配置，所以这里按渠道台账手工构建并缓存。
 * 缓存 key 带 updateTime，改配置后自然换新实例，不需要重启。
 *
 * @author itxinfei（心飞为你飞）
 */
@Component
@Slf4j
public class WechatPayServiceFactory {

    private final Map<String, WxPayService> serviceCache = new ConcurrentHashMap<>();

    @Resource
    private PayChannelService payChannelService;

    /**
     * 按商户取 WxPayService，渠道未启用或配置不完整直接抛业务异常。
     */
    public WxPayService get(Long enterpriseId) {
        PayChannel payChannel = this.payChannelService.findByEnterpriseId(enterpriseId,
                TradingConstant.TRADING_CHANNEL_WECHAT_PAY);
        if (ObjectUtil.isEmpty(payChannel)) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, TradingEnum.CONFIG_EMPTY.getValue());
        }
        return this.build(payChannel);
    }

    private WxPayService build(PayChannel payChannel) {
        JSONObject otherConfig = JSONUtil.parseObj(payChannel.getOtherConfig());
        String mchId = otherConfig.getStr("mchId");
        String apiV3Key = otherConfig.getStr("apiV3Key");
        String certSerialNo = otherConfig.getStr("mchSerialNo");

        if (StrUtil.isBlank(payChannel.getAppId()) || StrUtil.isBlank(mchId)
                || StrUtil.isBlank(apiV3Key) || StrUtil.isBlank(payChannel.getMerchantPrivateKey())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED,
                    "微信支付渠道配置不完整：appId / mchId / apiV3Key / 商户私钥 均必填");
        }
        if (StrUtil.isBlank(payChannel.getNotifyUrl())) {
            throw new CommonException(ErrorInfo.Code.TRADE_FAILED, "微信支付渠道未配置回调地址 notify_url");
        }

        String cacheKey = StrUtil.format("{}:{}:{}", payChannel.getId(), payChannel.getUpdateTime(),
                DigestUtil.md5Hex(payChannel.getMerchantPrivateKey()));
        return this.serviceCache.computeIfAbsent(cacheKey, key -> {
            try {
                WxPayConfig config = new WxPayConfig();
                config.setAppId(payChannel.getAppId());
                config.setMchId(mchId);
                config.setCertSerialNo(certSerialNo);
                config.setPrivateKeyString(payChannel.getMerchantPrivateKey());
                config.setApiV3Key(apiV3Key);
                config.setNotifyUrl(payChannel.getNotifyUrl());
                config.setUseSandboxEnv(false);

                WxPayService wxPayService = new WxPayServiceApacheHttpImpl();
                wxPayService.setConfig(config);
                log.info("构建微信支付 WxPayService：mchId={}, appId={}, certSerialNo={}",
                        mchId, payChannel.getAppId(), certSerialNo);
                return wxPayService;
            } catch (Exception e) {
                // WxPayConfig 会在 setConfig 阶段解析私钥/证书，占位值或格式错误直接在这里炸
                log.error("构建微信支付渠道失败：enterpriseId={}, mchId={}", payChannel.getEnterpriseId(), mchId, e);
                throw new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.format(
                        "微信支付渠道配置不合法，请检查 merchant_private_key 是否为 PKCS8 PEM、apiV3Key 与 mchSerialNo 是否正确：{}",
                        e.getMessage()));
            }
        });
    }

    /**
     * 把 WxJava 的异常收敛成本项目统一业务异常，日志保留原始微信错误码便于排查。
     */
    public static CommonException toBizException(String action, WxPayException e, String bizMessage) {
        String detail = StrUtil.format("{} 失败，微信返回 code={}, message={}",
                action, e.getReturnCode() == null ? e.getErrCode() : e.getReturnCode(), e.getReturnMsg() == null
                        ? e.getErrCodeDes() : e.getReturnMsg());
        return new CommonException(ErrorInfo.Code.TRADE_FAILED, StrUtil.isBlank(bizMessage) ? detail : bizMessage);
    }
}
