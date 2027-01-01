package com.itxinfei.housekeeping.orders.history.mapper;

import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrdersSync;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.orders.history.model.domain.StatDay;
import com.itxinfei.housekeeping.orders.history.model.domain.StatHour;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单统计
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-21
 */
public interface HistoryOrdersSyncMapper extends BaseMapper<HistoryOrdersSync> {


    List<StatHour> statForHour(@Param("queryDay") Integer queryDay);

}
