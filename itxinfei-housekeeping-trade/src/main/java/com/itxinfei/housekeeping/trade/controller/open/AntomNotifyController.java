package com.itxinfei.housekeeping.trade.controller.open;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alipay.global.api.tools.WebhookTool;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.config.AntomApiLogger;
import com.itxinfei.housekeeping.trade.config.AntomPayProperties;
import com.itxinfei.housekeeping.trade.service.NotifyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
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
import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

/**
 * Antom 支付异步通知（notifyPayment）。
 * <p>
 * 处理顺序固定为：读原始报文 → 用 antomPublicKey 验签（必须用未改动的 raw body）→ 校验时间窗口防重放
 * → 只处理 notifyType=PAYMENT_RESULT 且 paymentStatus=SUCCESS 的成功通知 → 落库 → 返回 ACK。
 * <p>
 * 验签不过一律非 200，让 Antom 重试；落库失败同样非 200，成功才回 ACK 停止重试。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@RestController("antomNotifyController")
@Tag(name = "白名单接口 - Antom 支付通知")
@RequestMapping("/open/notify")
public class AntomNotifyController {

    /**
     * Antom 要求的应答报文，逐字返回，否则会持续重推。
     */
    private static final String ACK = "{\"result\":{\"resultCode\":\"SUCCESS\",\"resultStatus\":\"S\",\"resultMessage\":\"success\"}}";

    /**
     * 通知时间容忍窗口，超窗视为重放。
     */
    private static final Duration REPLAY_WINDOW = Duration.ofMinutes(5);

    @Resource
    private NotifyService notifyService;

    @Resource
    private AntomPayProperties antomPayProperties;

    @Resource
    private AntomApiLogger antomApiLogger;

    @PostMapping("antom/{enterpriseId}")
    public ResponseEntity<String> antomPayNotify(HttpEntity<String> httpEntity,
                                                 @PathVariable("enterpriseId") Long enterpriseId,
                                                 HttpServletRequest request) {
        String rawBody = httpEntity.getBody();
        HttpHeaders headers = httpEntity.getHeaders();
        this.antomApiLogger.notify("notifyPayment", rawBody);

        // 商户标识不符直接拒绝，避免一个通知打进来乱改别的商户交易单
        if (ObjectUtil.notEqual(enterpriseId, this.antomPayProperties.getEnterpriseId())) {
            log.error("Antom 通知商户标识不符：path = {}, config = {}", enterpriseId, this.antomPayProperties.getEnterpriseId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if (StrUtil.isBlank(rawBody)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        // 签名串取自请求头，验签必须用原始 body，不能反序列化再序列化
        if (!this.verifySignature(request, headers, rawBody)) {
            log.error("Antom 通知验签失败：clientId = {}, requestTime = {}",
                    headers.getFirst("client-id"), headers.getFirst("request-time"));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!this.withinReplayWindow(headers.getFirst("request-time"))) {
            log.error("Antom 通知超出时间窗口，按重放处理：requestTime = {}", headers.getFirst("request-time"));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            this.dispatch(rawBody, enterpriseId);
        } catch (CommonException e) {
            log.error("Antom 通知处理失败：{}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        } catch (Exception e) {
            log.error("Antom 通知处理异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.ok(ACK);
    }

    private void dispatch(String rawBody, Long enterpriseId) throws CommonException {
        JSONObject body = JSONUtil.parseObj(rawBody);
        if (!"PAYMENT_RESULT".equals(body.getStr("notifyType"))) {
            log.info("Antom 非支付结果通知，忽略：notifyType = {}", body.getStr("notifyType"));
            return;
        }
        JSONObject result = body.getJSONObject("result");
        if (result == null || !"S".equals(result.getStr("resultStatus"))) {
            log.warn("Antom 通知本身为失败结果，不置付款：result = {}", result);
            return;
        }
        if (!"SUCCESS".equals(body.getStr("paymentStatus"))) {
            log.info("Antom 支付状态非 SUCCESS，暂不置付款：paymentStatus = {}", body.getStr("paymentStatus"));
            return;
        }
        BigDecimal payAmount = null;
        JSONObject amount = body.getJSONObject("paymentAmount");
        if (amount != null && StrUtil.isNotBlank(amount.getStr("value"))) {
            // Antom 金额是最小货币单位，换算成元做比对
            payAmount = new BigDecimal(amount.getStr("value")).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        }
        this.notifyService.antomPayNotify(body.getStr("paymentRequestId"), body.getStr("paymentId"),
                payAmount, rawBody, enterpriseId);
    }

    private boolean verifySignature(HttpServletRequest request, HttpHeaders headers, String rawBody) {
        String clientId = headers.getFirst("client-id");
        String requestTime = headers.getFirst("request-time");
        String signature = headers.getFirst("signature");
        if (StrUtil.hasBlank(clientId, requestTime, signature)) {
            return false;
        }
        try {
            return WebhookTool.checkSignature(request.getRequestURI(), request.getMethod(), clientId,
                    requestTime, signature, rawBody, this.antomPayProperties.getAntomPublicKey());
        } catch (Exception e) {
            log.error("Antom 验签过程异常：{}", e.getMessage());
            return false;
        }
    }

    private boolean withinReplayWindow(String requestTime) {
        if (StrUtil.isBlank(requestTime)) {
            return false;
        }
        try {
            OffsetDateTime time = OffsetDateTime.parse(requestTime);
            return Math.abs(Duration.between(time, OffsetDateTime.now()).toMinutes()) <= REPLAY_WINDOW.toMinutes();
        } catch (DateTimeParseException e) {
            log.warn("Antom request-time 解析失败：{}", requestTime);
            return false;
        }
    }
}
