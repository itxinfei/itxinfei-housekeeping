package com.itxinfei.housekeeping.trade.service;

import java.time.LocalDate;
import java.util.List;

/**
 * 日终对账服务（GAP-PAY-003）
 *
 * <p>每日 T+1 复核付款单与退款单：对历史中间态僵死单向支付渠道复核最新结果并回写、补偿通知订单侧；
 * 发现状态/金额/单边差异落 {@code reconciliation_diff} 差异表，供运营核查导出。
 * 渠道对账单文件下载属上线前对接项，本期以逐单渠道查询复核为准。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface ReconciliationService {

    /**
     * 对账指定日期的付款单与退款单
     *
     * @param reconcileDate 对账业务日期（T-1），为空取昨天
     * @return 本次落库的差异条数
     */
    int reconcile(LocalDate reconcileDate);

    /**
     * 按处理状态查询差异记录（运营核查/导出用）
     *
     * @param handleStatus 处理状态，为空查全部待处理
     * @param limit 上限
     * @return 差异记录
     */
    List<com.itxinfei.housekeeping.trade.model.domain.ReconciliationDiff> listDiff(String handleStatus, Integer limit);

    /**
     * 处理对账差异：标记已处理/忽略并留存复核备注（GAP-PAY-003 闭环）
     *
     * @param id         差异记录 id
     * @param handleStatus 目标处理状态：RESOLVED 已处理 / IGNORED 忽略
     * @param remark     复核说明
     */
    void handleDiff(Long id, String handleStatus, String remark);
}
