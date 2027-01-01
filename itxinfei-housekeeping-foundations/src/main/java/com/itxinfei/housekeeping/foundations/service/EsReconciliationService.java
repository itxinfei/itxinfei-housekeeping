package com.itxinfei.housekeeping.foundations.service;

import java.util.Map;

/**
 * ES 搜索索引对账补偿服务（GAP-FD-004）
 *
 * <p>以库表 {@code serve_sync} 为真源，每日复核 ES {@code serve_aggregation} 索引：
 * <ul>
 *     <li>DB 有、ES 无：补推文档（缺失补偿）；</li>
 *     <li>ES 有、DB 无：删除幽灵文档；</li>
 *     <li>双方都在：抽样比对关键字段，漂移则按库覆盖更新。</li>
 * </ul>
 * Canal 中断/消费失败导致的漂移由此任务兜底重建。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface EsReconciliationService {

    /**
     * 执行一次 DB ↔ ES 对账与补偿
     *
     * @return 各类补偿条数统计：{@code missing} 补推数、{@code ghost} 删幽灵数、{@code drift} 覆盖更新数、{@code diff} 未自动处理数
     */
    Map<String, Integer> reconcile();
}
