package com.itxinfei.housekeeping.orders.history.mapper;

import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrders;
import com.itxinfei.housekeeping.orders.history.model.dto.request.OrderStatisticsGroupReqDTO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-11
 */
public interface HistoryOrdersMapper extends BaseMapper<HistoryOrders> {

    Integer migrate(@Param("yesterDayStartTime") LocalDateTime yesterDayStartTime,
                    @Param("yesterDayEndTime") LocalDateTime yesterDayEndTime,
                    @Param("offset") Integer offset,
                    @Param("perNum") Integer perNum);

    /**
     * 多维统计分组聚合（OP-DASH-002）。
     *
     * @param req     查询条件
     * @param groupBy 白名单分组维度：date/city/serveType/serveItem
     * @return 分组聚合原始行
     */
    List<Map<String, Object>> groupStatistics(@Param("req") OrderStatisticsGroupReqDTO req,
                                              @Param("groupBy") String groupBy);

}
