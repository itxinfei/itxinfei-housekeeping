package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.trade.mapper.PayNotifyTaskMapper;
import com.itxinfei.housekeeping.trade.model.domain.PayApp;
import com.itxinfei.housekeeping.trade.model.domain.PayNotifyTask;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.service.PayAppService;
import com.itxinfei.housekeeping.trade.service.PayNotifyTaskService;
import com.itxinfei.housekeeping.redis.helper.LockHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 业务回调重试实现。
 * <p>
 * 签名约定：请求头 `X-Pay-Sign` = HMAC-SHA256(token, 原始 body) 的十六进制。
 * token 取配置 `xinfei.trade.notify.token`，为空时只发不签，仅限本地联调。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class PayNotifyTaskServiceImpl extends ServiceImpl<PayNotifyTaskMapper, PayNotifyTask>
        implements PayNotifyTaskService {

    @Value("${xinfei.trade.notify.token:}")
    private String notifyToken;

    @Value("${xinfei.trade.notify.timeout-seconds:10}")
    private int timeoutSeconds;

    @Value("${xinfei.trade.notify.batch-size:20}")
    private int batchSize;

    @Resource
    private PayAppService payAppService;

    @Resource
    private LockHelper lockHelper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public void createPaySuccessTask(Trading trading) {
        if (trading == null || StrUtil.isBlank(trading.getProductAppId())) {
            return;
        }
        PayApp payApp = this.payAppService.findByAppKey(trading.getProductAppId());
        // 应用未登记或没配回调地址，说明它走 MQ 或轮询，不建任务
        if (payApp == null || StrUtil.isBlank(payApp.getNotifyUrl())) {
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("tradingOrderNo", trading.getTradingOrderNo());
        payload.put("productOrderNo", trading.getProductOrderNo());
        payload.put("productAppId", trading.getProductAppId());
        payload.put("transactionId", trading.getTransactionId());
        payload.put("tradingChannel", trading.getTradingChannel());
        payload.put("tradingAmount", trading.getTradingAmount());
        payload.put("tradingState", trading.getTradingState() == null ? null : trading.getTradingState().getCode());
        payload.put("info", trading.getMemo());

        PayNotifyTask task = new PayNotifyTask();
        task.setPayAppId(payApp.getId());
        task.setAppKey(payApp.getAppKey());
        task.setTradingOrderNo(trading.getTradingOrderNo());
        task.setProductOrderNo(trading.getProductOrderNo());
        task.setNotifyType("PAY");
        task.setNotifyUrl(payApp.getNotifyUrl());
        task.setPayload(JSONUtil.toJsonStr(payload));
        task.setStatus(PayNotifyTask.STATUS_PENDING);
        task.setRetryCount(0);
        task.setNextRetryTime(LocalDateTime.now());
        try {
            super.save(task);
            log.info("已创建业务回调任务：app={}, tradingOrderNo={}", payApp.getAppKey(), trading.getTradingOrderNo());
        } catch (DuplicateKeyException e) {
            // 同一交易单的 PAY 通知只发一次，重复回调命中唯一键即忽略
            log.info("业务回调任务已存在，忽略：app={}, tradingOrderNo={}", payApp.getAppKey(), trading.getTradingOrderNo());
        }
    }

    @Override
    public int dispatchPending() {
        // 内部调度与 xxl-job 是两条入口，统一用同一把分布式锁，多实例也不会重复派发
        RLock lock = lockHelper.trylock("itxinfei-housekeeping:trade:pay-notify:dispatch", 0, 30000, TimeUnit.MILLISECONDS);
        if (lock == null) {
            return 0;
        }
        try {
            LambdaQueryWrapper<PayNotifyTask> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(PayNotifyTask::getStatus, PayNotifyTask.STATUS_PENDING, PayNotifyTask.STATUS_RETRY)
                    .and(q -> q.isNull(PayNotifyTask::getNextRetryTime)
                            .or().le(PayNotifyTask::getNextRetryTime, LocalDateTime.now()))
                    .orderByAsc(PayNotifyTask::getId)
                    .last("LIMIT " + Math.max(1, batchSize));
            List<PayNotifyTask> tasks = super.list(wrapper);
            int success = 0;
            for (PayNotifyTask task : tasks) {
                if (dispatch(task)) {
                    success++;
                }
            }
            return success;
        } finally {
            lockHelper.unlock(lock);
        }
    }

    /**
     * 内部兜底调度：不依赖 xxl-job 是否注册成功，到点自己派发。
     * 与 xxl 的 payNotifyJob 共用 dispatchPending 的锁，两条入口并存也安全。
     */
    @Scheduled(fixedDelayString = "${xinfei.trade.notify.dispatch-delay-ms:60000}",
            initialDelayString = "${xinfei.trade.notify.dispatch-initial-delay-ms:20000}")
    public void dispatchPendingScheduled() {
        try {
            int sent = dispatchPending();
            if (sent > 0) {
                log.info("内部调度派发业务回调成功 {} 条", sent);
            }
        } catch (Exception e) {
            log.warn("内部调度派发业务回调异常", e);
        }
    }

    private boolean dispatch(PayNotifyTask task) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(task.getNotifyUrl()))
                    .timeout(Duration.ofSeconds(Math.max(1, timeoutSeconds)))
                    .header("Content-Type", "application/json;charset=utf-8")
                    .header("X-Pay-App", task.getAppKey())
                    .header("X-Pay-Notify-Type", task.getNotifyType())
                    .POST(HttpRequest.BodyPublishers.ofString(task.getPayload(), StandardCharsets.UTF_8));
            if (StrUtil.isNotBlank(notifyToken)) {
                builder.header("X-Pay-Sign", sign(task.getPayload()));
            }
            HttpResponse<String> response = httpClient.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                markSuccess(task);
                return true;
            }
            markRetry(task, "HTTP " + response.statusCode() + " " + truncate(response.body()));
        } catch (Exception e) {
            log.warn("业务回调投递失败：app={}, tradingOrderNo={}", task.getAppKey(), task.getTradingOrderNo(), e);
            markRetry(task, truncate(e.getMessage()));
        }
        return false;
    }

    private void markSuccess(PayNotifyTask task) {
        task.setStatus(PayNotifyTask.STATUS_SUCCESS);
        task.setLastError(null);
        task.setNextRetryTime(null);
        super.updateById(task);
    }

    private void markRetry(PayNotifyTask task, String error) {
        int retried = (task.getRetryCount() == null ? 0 : task.getRetryCount()) + 1;
        task.setRetryCount(retried);
        task.setLastError(error);
        if (retried >= PayNotifyTask.MAX_RETRY) {
            task.setStatus(PayNotifyTask.STATUS_GIVE_UP);
            task.setNextRetryTime(null);
            log.error("业务回调重试 {} 次仍失败，转入人工：app={}, tradingOrderNo={}, err={}",
                    retried, task.getAppKey(), task.getTradingOrderNo(), error);
        } else {
            task.setStatus(PayNotifyTask.STATUS_RETRY);
            // 指数退避：1、2、4、8、16 分钟
            task.setNextRetryTime(LocalDateTime.now().plusMinutes(1L << (retried - 1)));
        }
        super.updateById(task);
    }

    private String sign(String body) {
        return new HMac(HmacAlgorithm.HmacSHA256, notifyToken.getBytes(StandardCharsets.UTF_8)).digestHex(body);
    }

    private String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() > 480 ? text.substring(0, 480) : text;
    }
}
