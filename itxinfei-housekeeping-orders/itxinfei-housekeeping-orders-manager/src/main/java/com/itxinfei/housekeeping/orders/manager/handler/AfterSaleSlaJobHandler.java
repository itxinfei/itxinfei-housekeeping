package com.itxinfei.housekeeping.orders.manager.handler;

import com.itxinfei.housekeeping.orders.manager.service.IAfterSaleTicketService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 售后工单 SLA 任务（需求文档 26 §2.4）
 * <p>建议调度：每 30 分钟一次；任务名 afterSaleSlaScan。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Component
@Slf4j
public class AfterSaleSlaJobHandler {

    @Resource
    private IAfterSaleTicketService afterSaleTicketService;

    /**
     * 超首响升级 + 待补充超时自动关闭
     */
    @XxlJob("afterSaleSlaScan")
    public void afterSaleSlaScan() {
        int handled = afterSaleTicketService.scanSla();
        log.info("售后工单 SLA 扫描完成，是否产生变更：{}", handled);
    }
}
