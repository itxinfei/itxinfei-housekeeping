package com.itxinfei.housekeeping.gateway.filter;


import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaTokenContext;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.model.SaRequestForReactor;
import cn.dev33.satoken.reactor.model.SaResponseForReactor;
import cn.dev33.satoken.reactor.model.SaStorageForReactor;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.constants.HeaderConstants;
import com.itxinfei.housekeeping.common.constants.SaTokenConstants;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.utils.Base64Utils;
import com.itxinfei.housekeeping.common.utils.JsonUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.gateway.properties.ApplicationProperties;
import com.itxinfei.housekeeping.gateway.utils.GatewayWebUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;


/**
 * token解析过滤器（sa-token）
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
public class TokenFilter implements GatewayFilter {

    /**
     * token header名称
     */
    private static final String HEADER_TOKEN = "Authorization";

    private ApplicationProperties applicationProperties;

    public TokenFilter(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    /**
     * Sa-Token 全局上下文默认是 ThreadLocal 实现，响应式链路里必须由过滤器显式塞入 modelBox，
     * 否则 StpUtil.checkLogin() 会抛 “SaTokenContext 上下文尚未初始化”。
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        SaTokenContext saTokenContext = SaManager.getSaTokenContext();
        saTokenContext.setContext(
                new SaRequestForReactor(exchange.getRequest()),
                new SaResponseForReactor(exchange.getResponse()),
                new SaStorageForReactor(exchange));
        return doFilter(exchange, chain)
                .doFinally(signalType -> saTokenContext.clearContext());
    }

    private Mono<Void> doFilter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // 1.黑名单和白名单校验
        // 1.1.黑名单校验
        String uri = GatewayWebUtils.getUri(exchange);
        log.info("uri : {}", uri);

        // 1.1.1 内部接口（/inner/**）仅供服务间 Feign 调用，外部经网关直访一律拒绝（GAP-API-003）
        if (isInnerApi(uri)) {
            return GatewayWebUtils.toResponse(exchange,
                    HttpStatus.FORBIDDEN.value(),
                    ErrorInfo.Msg.REQUEST_FORBIDDEN);
        }


        if (applicationProperties.getAccessPathBlackList().contains(uri)) {
            return GatewayWebUtils.toResponse(exchange,
                    HttpStatus.FORBIDDEN.value(),
                    ErrorInfo.Msg.REQUEST_FORBIDDEN);
        }
        // 1.2.访问白名单：支持 `/path/**` 前缀通配（如支付回调按商户号占位），其余精确匹配
        if (isWhiteList(uri)) {
            return chain.filter(exchange);
        }

        // 2.获取token
        String token = GatewayWebUtils.getRequestHeader(exchange, HEADER_TOKEN);
        if (StringUtils.isEmpty(token)) {
            return GatewayWebUtils.toResponse(exchange,
                    HttpStatus.FORBIDDEN.value(),
                    ErrorInfo.Msg.REQUEST_FORBIDDEN);
        }
        // 3.sa-token登录校验
        try {
            StpUtil.checkLogin();
        } catch (NotLoginException e) {
            return GatewayWebUtils.toResponse(exchange,
                    HttpStatus.FORBIDDEN.value(), "登录过期或访问被拒绝");
        }

        // 4.从sa-token会话获取当前用户信息
        CurrentUserInfo currentUserInfo = (CurrentUserInfo) StpUtil.getSession().get(SaTokenConstants.SESSION_USER_INFO_KEY);
        if (currentUserInfo == null) {
            return GatewayWebUtils.toResponse(exchange,
                    HttpStatus.FORBIDDEN.value(), "登录过期或访问被拒绝");
        }
        // 5.用户id和用户类型向后传递
        String userInfo = Base64Utils.encodeStr(JsonUtils.toJsonStr(currentUserInfo));

        // 5.1 一次性塞入向下游透传的用户信息/用户类型/请求id；必须用 mutate 后的新 exchange 传给过滤链，
        // 否则请求头不会带到下游服务（GAP：受理人/回复人身份未落库根因）
        ServerWebExchange mutated = exchange.mutate()
                .request(builder -> builder
                        .header(HeaderConstants.USER_INFO, userInfo)
                        .header(HeaderConstants.USER_TYPE, currentUserInfo.getUserType() + "")
                        .header(HeaderConstants.REQUEST_ID, IdUtil.getSnowflakeNextIdStr()))
                .build();
        // 6.请求放行
        return chain.filter(mutated);
    }

    /**
     * 判断是否为内部接口路径（任意层级含 `/inner/` 段）。
     * 内部接口仅服务间 Feign 调用可达，不对外暴露（GAP-API-003）。
     */
    private boolean isInnerApi(String uri) {
        return uri != null && uri.matches(".*/inner(/.*)?");
    }

    /**
     * 白名单命中：精确匹配优先；以 `/**` 结尾的条目按前缀匹配（去掉末尾 `/**`），用于支付回调等带商户号占位的路径。
     */
    private boolean isWhiteList(String uri) {
        List<String> whiteList = applicationProperties.getAccessPathWhiteList();
        if (whiteList == null || whiteList.isEmpty()) {
            return false;
        }
        for (String pattern : whiteList) {
            if (pattern.equals(uri)) {
                return true;
            }
            if (pattern.endsWith("/**")) {
                String prefix = pattern.substring(0, pattern.length() - 3);
                if (uri.startsWith(prefix)) {
                    return true;
                }
            }
        }
        return false;
    }
}
