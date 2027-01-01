package com.itxinfei.housekeeping.interceptor;

import com.itxinfei.housekeeping.common.constants.HeaderConstants;
import com.itxinfei.housekeeping.common.handler.RequestIdHandler;
import com.itxinfei.housekeeping.common.handler.UserInfoHandler;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.utils.Base64Utils;
import com.itxinfei.housekeeping.common.utils.InnerSignUtils;
import com.itxinfei.housekeeping.common.utils.JsonUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;

/**
 * 向下一个服务传递参数，用户信息、访问来源、访问id
 */import static com.itxinfei.housekeeping.common.constants.HeaderConstants.*;

/**
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@ConditionalOnBean(value = {UserInfoHandler.class, RequestIdHandler.class})
public class FeignInterceptor implements RequestInterceptor {
    private final UserInfoHandler userInfoHandler;
    private final RequestIdHandler requestIdHandler;

    /**
     * 内部调用签名密钥，为空则不签名（服务端同样跳过校验）
     */
    private final String innerSignSecret;

    private final boolean innerSignEnabled;

    public FeignInterceptor(UserInfoHandler userInfoHandler,
                            RequestIdHandler requestIdHandler,
                            @Value("${xinfei.inner.sign.secret:}") String innerSignSecret,
                            @Value("${xinfei.inner.sign.enabled:true}") boolean innerSignEnabled) {
        this.userInfoHandler = userInfoHandler;
        this.requestIdHandler = requestIdHandler;
        this.innerSignSecret = innerSignSecret;
        this.innerSignEnabled = innerSignEnabled;
    }

    /**
     * 将用户信息base64格式编码，传递到下一个微服务
     * @param requestTemplate
     */
    @Override
    public void apply(RequestTemplate requestTemplate) {
//         1.用户信息
        CurrentUserInfo userInfo = userInfoHandler.currentUserInfo();
        String userInfoStr = Base64Utils.encodeStr(JsonUtils.toJsonStr(userInfo));
        requestTemplate.header(USER_INFO, userInfoStr);
        // 2.访问来源信息
        requestTemplate.header(HeaderConstants.REQUEST_ORIGIN_FLAG, REQUEST_ORIGIN_FLAG_INNER);
        // 3.访问id
        requestTemplate.header(REQUEST_ID, requestIdHandler.getRequestId());
        // 4.内部接口签名（GAP-API-003）：未配置密钥时双方均跳过校验
        if (innerSignEnabled && innerSignSecret != null && !innerSignSecret.isEmpty()) {
            String timestamp = String.valueOf(System.currentTimeMillis());
            requestTemplate.header(HeaderConstants.INNER_TIMESTAMP, timestamp);
            requestTemplate.header(HeaderConstants.INNER_SIGN,
                    InnerSignUtils.sign(innerSignSecret, requestTemplate.method(), requestTemplate.url(), Long.parseLong(timestamp)));
        }
        // 5.Seata 全局事务 XID 透传：处于全局事务中才带，供下游服务注册分支、参与回滚；
        //   未接入 Seata 或不在事务中时不加该请求头（详见 SeataXidUtils）
        String xid = SeataXidUtils.currentXid();
        if (xid != null && !xid.isEmpty()) {
            requestTemplate.header(SeataXidUtils.HEADER_XID, xid);
        }

    }
}
