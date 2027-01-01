package com.itxinfei.housekeeping.orders.history.service;

import com.itxinfei.housekeeping.orders.history.model.dto.request.OrderStatisticsGroupReqDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.OrderStatisticsGroupResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.OperationHomePageResDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author itxinfei（心飞为你飞）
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

    /**
     * 分组统计报表导出（OP-DASH-003），与统计报表页面同口径。
     *
     * @param req      分组查询条件
     * @param response 响应体
     */
    void exportGroupStatistics(OrderStatisticsGroupReqDTO req, HttpServletResponse response) throws IOException;
}
