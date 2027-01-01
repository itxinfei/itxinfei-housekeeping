package com.itxinfei.housekeeping.common.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * 内部接口（/inner/**）调用签名工具。
 *
 * <p>签名内容：请求方法 + URI + 时间戳，HMAC-SHA256(secret) 后转小写十六进制。
 * 校验方需同时校验时间戳窗口，防止签名重放（GAP-API-003）。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public class InnerSignUtils {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private InnerSignUtils() {
    }

    /**
     * 生成内部调用签名
     *
     * @param secret    签名密钥
     * @param method    请求方法（GET/POST...）
     * @param uri       请求路径
     * @param timestamp 毫秒时间戳
     * @return 小写十六进制签名
     */
    public static String sign(String secret, String method, String uri, long timestamp) {
        String content = method + "\n" + uri + "\n" + timestamp;
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return HexFormat.of().formatHex(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("生成内部调用签名失败", e);
        }
    }

    /**
     * 常量时间比较，避免计时侧信道
     */
    public static boolean matches(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }
}
