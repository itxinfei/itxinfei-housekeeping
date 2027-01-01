package com.itxinfei.housekeeping.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.trade.model.domain.SettlementRefundHold;
import org.apache.ibatis.annotations.Mapper;

/**
 * 已结算退款待扣回登记 Mapper（GAP-SET-001，S4-A5）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Mapper
public interface SettlementRefundHoldMapper extends BaseMapper<SettlementRefundHold> {
}
