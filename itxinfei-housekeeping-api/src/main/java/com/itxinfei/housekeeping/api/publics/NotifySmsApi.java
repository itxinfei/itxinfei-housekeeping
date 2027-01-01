package com.itxinfei.housekeeping.api.publics;

import com.itxinfei.housekeeping.api.publics.dto.request.NotifySmsSendReqDTO;
import com.itxinfei.housekeeping.api.publics.dto.response.BooleanResDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 通知类短信内部接口（订单进度、认证结果、账号状态等触达）。
 *
 * <p>当前为测试假通道：服务端本地渲染模板并留痕，不接真实短信平台。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-publics", value = "itxinfei-housekeeping-publics", path = "/publics/inner/notify-sms")
public interface NotifySmsApi {

    /**
     * 发送通知类短信。
     *
     * @param req 下发请求（手机号、类型编码、模板变量）
     * @return 是否受理成功
     */
    @PostMapping("/send")
    BooleanResDTO send(@RequestBody NotifySmsSendReqDTO req);
}
