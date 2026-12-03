package com.itxinfei.xfjz.mvc.handler;

import com.itxinfei.xfjz.common.handler.UserInfoHandler;
import com.itxinfei.xfjz.common.model.CurrentUserInfo;
import com.itxinfei.xfjz.mvc.utils.UserContext;
import org.springframework.stereotype.Component;

@Component
public class UserInfoHandlerImpl implements UserInfoHandler {
    @Override
    public CurrentUserInfo currentUserInfo() {
        return UserContext.currentUser();
    }
}
