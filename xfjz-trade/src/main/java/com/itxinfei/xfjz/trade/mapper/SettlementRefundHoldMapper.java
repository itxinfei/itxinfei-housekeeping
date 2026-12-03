package com.itxinfei.xfjz.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfjz.trade.model.domain.SettlementRefundHold;
import org.apache.ibatis.annotations.Mapper;

/**
 * 已结算退款待扣回登记 Mapper（GAP-SET-001，S4-A5）。
 *
 * @author itxinfei
 */
@Mapper
public interface SettlementRefundHoldMapper extends BaseMapper<SettlementRefundHold> {
}
