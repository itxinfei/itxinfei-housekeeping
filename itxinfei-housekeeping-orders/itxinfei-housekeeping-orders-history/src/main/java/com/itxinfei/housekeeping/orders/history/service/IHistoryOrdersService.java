package com.itxinfei.housekeeping.orders.history.service;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.orders.history.model.domain.HistoryOrders;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersListQueryReqDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.request.HistoryOrdersPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersListResDTO;
import com.itxinfei.housekeeping.orders.history.model.dto.response.HistoryOrdersPageResDTO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-11
 */
public interface IHistoryOrdersService extends IService<HistoryOrders> {

    /**
     * 用户端滚动查询列表
     * @param historyOrdersListQueryReqDTO
     * @return
     */
    List<HistoryOrdersListResDTO> queryUserOrderForList(HistoryOrdersListQueryReqDTO historyOrdersListQueryReqDTO);

    /**
     * 管理端分页查询历史订单
     *
     * @param historyOrdersPageQueryReqDTO
     * @return
     */
    PageResult<HistoryOrdersPageResDTO> queryForPage(HistoryOrdersPageQueryReqDTO historyOrdersPageQueryReqDTO);

    /**
     * 运营端订单明细导出（OP-ORD-005），单次 ≤10000 条，流式写出 Excel。
     *
     * @param req      查询条件（复用历史订单分页条件）
     * @param response 响应流
     */
    void exportOrders(HistoryOrdersPageQueryReqDTO req, HttpServletResponse response) throws IOException;

    HistoryOrdersDetailResDTO getDetailById(Long id);

    /**
     * 根据id列表获取已经存在的历史订单id列表
     * @param ids ids列表
     * @return
     */
    List<Long> queryExistIdsByIds(List<Long> ids);

    /**
     * 迁移历史订单
     */
    void migrate();

    /**
     * 删除已经迁移完成的订单
     */
    void deleteMigrated();
}
