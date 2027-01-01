package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.foundations.model.dto.request.LoginReqDTO;

/**
 * 登录相关业务
 * @author itxinfei（心飞为你飞）
 */
public interface ILoginService {
    /**
     * 运营员登录
     *
     * @param loginReqDTO 运营人员登录请求模型
     * @return token
     */
    String login(LoginReqDTO loginReqDTO);
}
