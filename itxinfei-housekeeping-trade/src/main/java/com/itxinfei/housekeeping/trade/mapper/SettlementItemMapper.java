package com.itxinfei.housekeeping.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.trade.model.domain.SettlementItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 结算单明细 Mapper 接口（GAP-SET-001）
 *
 * @author itxinfei（心飞为你飞）
 */
@Mapper
public interface SettlementItemMapper extends BaseMapper<SettlementItem> {
}
