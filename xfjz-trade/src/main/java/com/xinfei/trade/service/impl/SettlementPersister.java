package com.xinfei.trade.service.impl;

import com.xinfei.trade.mapper.SettlementItemMapper;
import com.xinfei.trade.mapper.SettlementMapper;
import com.xinfei.trade.model.domain.Settlement;
import com.xinfei.trade.model.domain.SettlementItem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 结算单落库事务组件（独立 Bean，避免自调用导致 {@code @Transactional} 失效）。
 *
 * @author itxinfei
 */
@Component
public class SettlementPersister {

    @Resource
    private SettlementMapper settlementMapper;
    @Resource
    private SettlementItemMapper settlementItemMapper;

    /**
     * 同一事务内落结算单与明细，明细回填结算单 id。
     */
    @Transactional(rollbackFor = Exception.class)
    public void persist(Settlement settlement, List<SettlementItem> items) {
        settlementMapper.insert(settlement);
        for (SettlementItem item : items) {
            item.setSettlementId(settlement.getId());
            settlementItemMapper.insert(item);
        }
    }
}
