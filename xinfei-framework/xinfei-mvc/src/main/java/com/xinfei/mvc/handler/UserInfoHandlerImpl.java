package com.xinfei.mvc.handler;

import com.xinfei.common.handler.UserInfoHandler;
import com.xinfei.common.model.CurrentUserInfo;
import com.xinfei.mvc.utils.UserContext;
import org.springframework.stereotype.Component;

@Component
public class UserInfoHandlerImpl implements UserInfoHandler {
    @Override
    public CurrentUserInfo currentUserInfo() {
        return UserContext.currentUser();
    }
}
