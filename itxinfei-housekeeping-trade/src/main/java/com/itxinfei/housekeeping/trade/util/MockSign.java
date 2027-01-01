package com.itxinfei.housekeeping.trade.util;

import cn.hutool.crypto.SecureUtil;

/**
 * 模拟支付回调签名。
 * <p>
 * 微信/支付宝的回调验签由官方 SDK 完成，MOCK 渠道没有官方渠道，用 HMAC-SHA256 顶替，
 * 目的是让"验签失败拒绝、验签通过放行"这条分支在离线环境也能被真实覆盖。
 *
 * @author itxinfei（心飞为你飞）
 */
public final class MockSign {

    private MockSign() {
    }

    /**
     * 计算签名：HMAC-SHA256(tradingOrderNo|amount|enterpriseId|timestamp, secret)
     */
    public static String sign(Long tradingOrderNo, String amount, Long enterpriseId, Long timestamp, String secret) {
        String raw = tradingOrderNo + "|" + amount + "|" + enterpriseId + "|" + timestamp;
        return SecureUtil.hmacSha256(secret).digestHex(raw);
    }

    /**
     * 校验签名，长度或内容不符一律视为失败
     */
    public static boolean verify(Long tradingOrderNo, String amount, Long enterpriseId, Long timestamp,
                                 String secret, String sign) {
        if (tradingOrderNo == null || amount == null || enterpriseId == null || timestamp == null || sign == null) {
            return false;
        }
        String expect = sign(tradingOrderNo, amount, enterpriseId, timestamp, secret);
        return expect.equalsIgnoreCase(sign.trim());
    }
}
