package com.itxinfei.housekeeping.foundations.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.housekeeping.common.constants.SaTokenConstants;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.expcetions.RequestForbiddenException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.foundations.model.domain.Operator;
import com.itxinfei.housekeeping.foundations.model.dto.request.LoginReqDTO;
import com.itxinfei.housekeeping.foundations.service.ILoginService;
import com.itxinfei.housekeeping.foundations.service.IOperatorService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * @author itxinfei（心飞为你飞）
 */
@Service
public class LoginServiceImpl implements ILoginService {

    @Resource
    private IOperatorService operatorService;
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 运营员登录
     *
     * @param loginReqDTO 运营人员登录请求模型
     * @return token
     */
    @Override
    public String login(LoginReqDTO loginReqDTO) {

        Operator operator = operatorService.findByUsername(loginReqDTO.getUsername());
        if (operator == null) {
            throw new RequestForbiddenException("账号或密码错误，请重新输入");
        }
        // 比对密码
        if (!passwordEncoder.matches(loginReqDTO.getPassword(), operator.getPassword())) {
            throw new RequestForbiddenException("账号或密码错误，请重新输入");
        }
        return login(operator.getId(), operator.getName(), operator.getAvatar(), UserType.OPERATION);
    }

    /**
     * sa-token登录并返回token
     *
     * @param id       用户id
     * @param name     用户姓名/昵称
     * @param avatar   头像
     * @param userType 用户类型
     * @return token
     */
    private String login(Long id, String name, String avatar, Integer userType) {
        CurrentUserInfo currentUserInfo = new CurrentUserInfo(id, name, avatar, userType);
        StpUtil.login(currentUserInfo.getUserType() + SaTokenConstants.LOGIN_ID_SEPARATOR + currentUserInfo.getId());
        StpUtil.getSession().set(SaTokenConstants.SESSION_USER_INFO_KEY, currentUserInfo);
        return StpUtil.getTokenValue();
    }
}
