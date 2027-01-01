package com.itxinfei.housekeeping.trade.config;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.trade.model.domain.PayChannel;
import com.itxinfei.housekeeping.trade.service.PayChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 支付渠道启动自检。
 * <p>
 * 只告警不拦启动：MOCK/OFFLINE 要在无凭据环境里跑通全链路，
 * 微信/支付宝缺配置时问题必须提前在启动日志里暴露，而不是等用户点支付才发现。
 *
 * @author itxinfei（心飞为你飞）
 */
@Component
@Slf4j
public class PayChannelStartupChecker implements ApplicationRunner {

    @Resource
    private PayChannelService payChannelService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            this.check(PayChannelEnum.WECHAT_PAY, "微信支付");
            this.check(PayChannelEnum.ALI_PAY, "支付宝");
        } catch (Exception e) {
            // 自检本身不能影响交易服务启动
            log.warn("[支付自检] 执行异常，忽略不影响启动：{}", e.getMessage());
        }
    }

    private void check(PayChannelEnum channel, String label) {
        List<PayChannel> channels = this.payChannelService.findPayChannelList(channel.name());
        if (channels.isEmpty()) {
            log.warn("[支付自检] {} 没有启用渠道（enable_flag 全为 NO），该渠道不可用", label);
            return;
        }
        for (PayChannel payChannel : channels) {
            List<String> problems = this.validate(channel, payChannel);
            if (problems.isEmpty()) {
                log.info("[支付自检] {} 渠道 enterpriseId={} 配置完整", label, payChannel.getEnterpriseId());
            } else {
                log.warn("[支付自检] {} 渠道 enterpriseId={} 配置不完整：{}",
                        label, payChannel.getEnterpriseId(), problems);
            }
        }
    }

    private List<String> validate(PayChannelEnum channel, PayChannel payChannel) {
        List<String> problems = new ArrayList<>();
        if (StrUtil.isBlank(payChannel.getAppId())) {
            problems.add("app_id 为空");
        }
        if (StrUtil.isBlank(payChannel.getNotifyUrl())) {
            problems.add("notify_url 为空");
        } else if (this.isUnreachableUrl(payChannel.getNotifyUrl())) {
            problems.add("notify_url 是内网/本机地址，三方回调打不进来");
        }

        if (!this.isPrivateKeyUsable(payChannel.getMerchantPrivateKey())) {
            problems.add("merchant_private_key 不是合法的 PKCS8 私钥（可能还是占位值）");
        }

        JSONObject otherConfig = JSONUtil.parseObj(StrUtil.blankToDefault(payChannel.getOtherConfig(), "{}"));
        if (PayChannelEnum.WECHAT_PAY == channel) {
            if (StrUtil.isBlank(otherConfig.getStr("mchId"))) {
                problems.add("other_config.mchId 为空");
            }
            if (StrUtil.isBlank(otherConfig.getStr("mchSerialNo"))) {
                problems.add("other_config.mchSerialNo 为空");
            }
            if (StrUtil.isBlank(otherConfig.getStr("apiV3Key"))) {
                problems.add("other_config.apiV3Key 为空");
            }
        } else if (PayChannelEnum.ALI_PAY == channel) {
            if (StrUtil.isBlank(payChannel.getPublicKey())) {
                problems.add("public_key 为空");
            }
        }
        return problems;
    }

    private boolean isUnreachableUrl(String url) {
        return StrUtil.containsAny(url, "127.0.0.1", "localhost", "192.168.", "172.16.", "10.0.", "10.1.");
    }

    /**
     * 私钥可用性：支付宝 SDK 允许不带 PEM 头的纯 base64，微信要求 PKCS8 PEM，
     * 所以统一按“去头尾、去空白后能否 base64 解码且长度够”判断，避免误报。
     */
    private boolean isPrivateKeyUsable(String privateKey) {
        if (StrUtil.isBlank(privateKey)) {
            return false;
        }
        String cleaned = privateKey.replaceAll("-{5}[A-Za-z ]+-{5}", "").replaceAll("\\s", "");
        // 占位值通常只有几十个字符，合法私钥 base64 长度远大于 200
        if (cleaned.length() < 200) {
            return false;
        }
        try {
            java.util.Base64.getDecoder().decode(cleaned);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
