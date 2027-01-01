package com.itxinfei.housekeeping.mvc.filter;

import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.constants.HeaderConstants;
import com.itxinfei.housekeeping.common.utils.InnerSignUtils;
import com.itxinfei.housekeeping.common.utils.IoUtils;
import com.itxinfei.housekeeping.common.utils.JsonUtils;
import com.itxinfei.housekeeping.mvc.model.Result;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 内部接口（/inner/**）调用签名校验过滤器。
 *
 * <p>网关已拦截外部对 /inner/** 的直访（GAP-API-003），本过滤器是服务侧第二道防线：
 * 仅放行携带合法 HMAC-SHA256 签名的服务间 Feign 调用，防止内网越权调用。</p>
 *
 * <p>启用条件：配置 xinfei.inner.sign.secret 非空；未配置时跳过校验并告警，
 * 便于灰度上线（不影响现网）。可通过 xinfei.inner.sign.enabled=false 应急关闭。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InnerSignFilter implements Filter {

    private final String secret;

    private final boolean enabled;

    /**
     * 签名有效窗口（秒），默认 5 分钟
     */
    private final long expireSeconds;

    public InnerSignFilter(@Value("${xinfei.inner.sign.secret:}") String secret,
                           @Value("${xinfei.inner.sign.enabled:true}") boolean enabled,
                           @Value("${xinfei.inner.sign.expire-seconds:300}") long expireSeconds) {
        this.secret = secret;
        this.enabled = enabled;
        this.expireSeconds = expireSeconds;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        // 1.只处理内部接口
        if (!request.getRequestURI().contains("/inner")) {
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }
        // 2.未启用（开关关闭或密钥未配置）：跳过，避免影响未配置签名的环境
        if (!enabled || secret == null || secret.isEmpty()) {
            log.warn("内部接口签名校验未启用，/inner/** 可被内网直接访问，请配置 xinfei.inner.sign.secret");
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }
        // 3.取签名头
        String sign = request.getHeader(HeaderConstants.INNER_SIGN);
        String timestampStr = request.getHeader(HeaderConstants.INNER_TIMESTAMP);
        if (sign == null || sign.isEmpty() || timestampStr == null || timestampStr.isEmpty()) {
            reject(servletResponse);
            return;
        }
        // 4.时间戳窗口校验
        long timestamp;
        try {
            timestamp = Long.parseLong(timestampStr);
        } catch (NumberFormatException e) {
            reject(servletResponse);
            return;
        }
        if (Math.abs(System.currentTimeMillis() - timestamp) > expireSeconds * 1000) {
            reject(servletResponse);
            return;
        }
        // 5.签名比对
        String expected = InnerSignUtils.sign(secret, request.getMethod(), request.getRequestURI(), timestamp);
        if (!InnerSignUtils.matches(expected, sign)) {
            reject(servletResponse);
            return;
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    /**
     * 拒绝访问：响应体与网关口径一致（HTTP 200 + code=403）
     */
    private void reject(ServletResponse servletResponse) throws IOException {
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        byte[] bytes = JsonUtils.toJsonStr(Result.error(HttpServletResponse.SC_FORBIDDEN, ErrorInfo.Msg.REQUEST_FORBIDDEN))
                .getBytes(StandardCharsets.UTF_8);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        IoUtils.write(response.getOutputStream(), false, bytes);
    }
}
