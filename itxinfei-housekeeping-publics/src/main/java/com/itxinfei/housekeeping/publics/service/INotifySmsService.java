package com.itxinfei.housekeeping.publics.service;

import com.itxinfei.housekeeping.api.publics.dto.request.NotifySmsSendReqDTO;

/**
 * 通知类短信服务（订单进度、认证结果、账号状态等触达）。
 *
 * @author itxinfei（心飞为你飞）
 */
public interface INotifySmsService {

    /**
     * 发送通知类短信（测试假通道：本地渲染模板并留痕，不接真实平台）。
     *
     * @param req 下发请求
     * @return 是否受理成功
     */
    boolean send(NotifySmsSendReqDTO req);
}
