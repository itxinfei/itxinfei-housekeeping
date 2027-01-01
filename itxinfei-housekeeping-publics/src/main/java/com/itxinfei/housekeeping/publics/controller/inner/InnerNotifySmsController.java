package com.itxinfei.housekeeping.publics.controller.inner;

import com.itxinfei.housekeeping.api.publics.NotifySmsApi;
import com.itxinfei.housekeeping.api.publics.dto.request.NotifySmsSendReqDTO;
import com.itxinfei.housekeeping.api.publics.dto.response.BooleanResDTO;
import com.itxinfei.housekeeping.publics.service.INotifySmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口 - 通知类短信。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController
@RequestMapping("/inner/notify-sms")
@Tag(name = "内部接口 - 通知类短信")
public class InnerNotifySmsController implements NotifySmsApi {

    @Resource
    private INotifySmsService notifySmsService;

    @Override
    @Operation(summary = "发送通知类短信（假通道）")
    public BooleanResDTO send(NotifySmsSendReqDTO req) {
        return new BooleanResDTO(notifySmsService.send(req));
    }
}
