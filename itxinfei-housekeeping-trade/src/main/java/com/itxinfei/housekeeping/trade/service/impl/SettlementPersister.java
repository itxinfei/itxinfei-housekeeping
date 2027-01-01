package com.itxinfei.housekeeping.trade.service.impl;

import com.itxinfei.housekeeping.trade.mapper.SettlementItemMapper;
import com.itxinfei.housekeeping.trade.mapper.SettlementMapper;
import com.itxinfei.housekeeping.trade.model.domain.Settlement;
import com.itxinfei.housekeeping.trade.model.domain.SettlementItem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 结算单落库事务组件（独立 Bean，避免自调用导致 {@code @Transactional} 失效）。
 *
 * @author itxinfei（心飞为你飞）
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

    /**
     * 同一事务内：更新结算单表头 + 追加人工调整明细。
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateWithItem(Settlement settlement, SettlementItem adjustItem) {
        settlementMapper.updateById(settlement);
        settlementItemMapper.insert(adjustItem);
    }

    /**
     * 同一事务内：更新结算单表头 + 批量追加明细（S4-A5 退款扣回负项）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateWithItems(Settlement settlement, List<SettlementItem> items) {
        settlementMapper.updateById(settlement);
        for (SettlementItem item : items) {
            item.setSettlementId(settlement.getId());
            settlementItemMapper.insert(item);
        }
    }

    /**
     * 同一事务内：仅更新结算单表头（确认/异议/打款/归档/异议回复）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Settlement settlement) {
        settlementMapper.updateById(settlement);
    }
}
