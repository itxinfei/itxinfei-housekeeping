package com.itxinfei.housekeeping.foundations.handler;

import com.itxinfei.housekeeping.foundations.service.EsReconciliationService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 基础数据定时任务
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class FoundationXxlJobHandler {

    @Resource
    private EsReconciliationService esReconciliationService;

    /**
     * ES 索引日终对账补偿（GAP-FD-004）：库表 serve_sync 为真源，补缺失、删幽灵、覆盖漂移。
     * 调度建议：每日凌晨 Canal 延迟回落后执行一次。
     */
    @XxlJob("esReconcileJob")
    public void esReconcileJob() {
        Map<String, Integer> result = esReconciliationService.reconcile();
        XxlJobHelper.log("ES 对账完成：{}", result);
        log.info("ES 对账完成：{}", result);
    }
}
