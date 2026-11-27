package com.xinfei.orders.history.service;

import com.xinfei.orders.history.model.dto.request.OrderStatisticsGroupReqDTO;
import com.xinfei.orders.history.model.dto.response.OrderStatisticsGroupResDTO;
import com.xinfei.orders.history.model.dto.response.OperationHomePageResDTO;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author itxinfei
 */
public interface OrdersStatisticsService {
    /**
     * 运营端首页数据
     *
     * @param minTime 开始时间
     * @param maxTime 结束时间
     * @return 首页数据
     */
    OperationHomePageResDTO homePage(LocalDateTime minTime, LocalDateTime maxTime);

    /**
     * 导出统计数据
     *
     * @param minTime 开始时间
     * @param maxTime 结束时间
     */
    void downloadStatistics(LocalDateTime minTime, LocalDateTime maxTime) throws IOException;

    /**
     * 订单多维统计分组（OP-DASH-002）。
     *
     * @param req 分组查询条件
     * @return 各分组聚合结果
     */
    List<OrderStatisticsGroupResDTO> groupStatistics(OrderStatisticsGroupReqDTO req);
}
