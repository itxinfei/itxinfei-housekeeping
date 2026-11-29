package com.xinfei.trade.controller.open;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.xinfei.common.expcetions.CommonException;
import com.xinfei.trade.service.NotifyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 支付结果的通知
 */
@RestController("openNotifyController")
@Tag(name = "白名单接口 - 支付通知")
@RequestMapping("/open/notify")
public class NotifyController {

    @Resource
    private NotifyService notifyService;

    /**
     * 微信支付成功回调（成功后无需响应内容）
     *
     * @param httpEntity   微信请求信息
     * @param enterpriseId 商户id
     * @return 正常响应200，否则响应500
     */
    @PostMapping("wx/{enterpriseId}")
    public ResponseEntity<Object> wxPayNotify(HttpEntity<String> httpEntity,
                                              @PathVariable("enterpriseId") Long enterpriseId) {
        try {
            HttpHeaders headers = httpEntity.getHeaders();
            //构建微信签名头对象
            SignatureHeader header = new SignatureHeader();
            header.setSerial(headers.getFirst("Wechatpay-Serial")); //证书序列号（微信平台）
            header.setNonce(headers.getFirst("Wechatpay-Nonce")); //随机串
            header.setTimeStamp(headers.getFirst("Wechatpay-Timestamp")); //时间戳
            header.setSignature(headers.getFirst("Wechatpay-Signature")); //签名字符串

            //微信通知的业务处理：验签 + 解密由 WxJava 完成
            String body = httpEntity.getBody();
            String eventType = StrUtil.blankToDefault(JSONUtil.parseObj(body).getStr("event_type"), "");
            if (StrUtil.startWith(eventType, "REFUND.")) {
                // 退款结果通知：结构不同，走退款专用解析
                this.notifyService.wxRefundNotify(body, header, enterpriseId);
            } else {
                this.notifyService.wxPayNotify(body, header, enterpriseId);
            }
        } catch (CommonException e) {
            Map<String, Object> result = MapUtil.<String, Object>builder()
                    .put("code", "FAIL")
                    .put("message", e.getMessage())
                    .build();
            //响应500，让微信重试
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
        return ResponseEntity.ok(null);
    }

    /**
     * 支付宝支付成功回调（成功后需要响应success）
     *
     * @param enterpriseId 商户id
     * @return 正常响应200，否则响应500
     */
    @PostMapping("alipay/{enterpriseId}")
    public ResponseEntity<String> aliPayNotify(HttpServletRequest request,
                                               @PathVariable("enterpriseId") Long enterpriseId) {
        try {
            //支付宝通知的业务处理
            this.notifyService.aliPayNotify(request, enterpriseId);
        } catch (CommonException e) {
            //响应500
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.ok("success");
    }
}
