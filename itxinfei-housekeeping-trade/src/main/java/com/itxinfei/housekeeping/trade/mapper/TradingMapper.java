package com.itxinfei.housekeeping.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import org.apache.ibatis.annotations.Mapper;

/**
 * 交易订单表Mapper接口
 */
@Mapper
public interface TradingMapper extends BaseMapper<Trading> {

}
