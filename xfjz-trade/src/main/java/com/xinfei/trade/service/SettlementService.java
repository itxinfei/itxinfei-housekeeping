package com.xinfei.trade.service;

import java.util.List;

/**
 * 结算生成服务（Sprint4 S4-A3，GAP-SET-001）。
 *
 * <p>按结算周期扫描已完成且过售后期的服务单，按主体聚合生成结算单与明细；
 * 同一主体同一周期幂等（唯一键 + Redis 锁），汇总金额由明细复算校验。
 * 本期"做账不做钱"：不做自动代付/提现，仅生成待确认结算单。</p>
 *
 * @author itxinfei
 */
public interface SettlementService {

    /**
     * 生成本期结算单。
     *
     * @return 本次新生成的结算单数量
     */
    int generateSettlements();

    /**
     * 批量回写服务单为已结算（出单成功后的闭环，失败仅告警不回滚出单）。
     *
     * @param serveIds 已出单的服务单 id 列表
     */
    void markSettled(List<Long> serveIds);
}
