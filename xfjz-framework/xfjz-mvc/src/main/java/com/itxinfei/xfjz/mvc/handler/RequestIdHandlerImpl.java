package com.itxinfei.xfjz.mvc.handler;

import cn.hutool.core.util.IdUtil;
import com.itxinfei.xfjz.common.constants.HeaderConstants;
import com.itxinfei.xfjz.common.handler.RequestIdHandler;
import com.itxinfei.xfjz.common.model.CurrentUserInfo;
import com.itxinfei.xfjz.common.utils.StringUtils;
import com.itxinfei.xfjz.mvc.utils.RequestUtils;
import com.itxinfei.xfjz.mvc.utils.UserContext;
import org.springframework.stereotype.Component;

/**
 * @author itxinfei
 */
@Component
public class RequestIdHandlerImpl implements RequestIdHandler {
    @Override
    public String getRequestId() {
        // 从请求header头中获取请求id,获取不到id，生成新的请求id
        CurrentUserInfo currentUserInfo = UserContext.currentUser();
        if(currentUserInfo == null) {
            return null;
        }
        String requestId = RequestUtils.getValueFromHeader(HeaderConstants.REQUEST_ID);
        if (StringUtils.isEmpty(requestId)) {
            return IdUtil.getSnowflakeNextIdStr();
        } else {
            return requestId;
        }
    }
}
