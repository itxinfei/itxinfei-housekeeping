package com.itxinfei.housekeeping.orders.base.mapper;

import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderUpdateStatusDTO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
public interface OrdersMapper extends BaseMapper<Orders> {


}
