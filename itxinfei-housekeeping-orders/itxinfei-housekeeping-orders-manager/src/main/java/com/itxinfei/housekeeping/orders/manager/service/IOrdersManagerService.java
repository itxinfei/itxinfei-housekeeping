package com.itxinfei.housekeeping.orders.manager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderAssignReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersPayReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.PlaceOrderReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.ExceptionOrderPageReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.ExceptionOrderResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationDashboardSummaryResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOverTimeCountResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersPayResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.PlaceOrderResDTO;

import java.util.List;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-10
 */
public interface IOrdersManagerService extends IService<Orders> {

    /**
     * @param ids
     * @return
     */
    List<Orders> batchQuery(List<Long> ids);

    /**
     * 批量查询订单券分摊快照三字段（支付时固化，供结算读取）。
     *
     * @param orderIds 订单id列表
     * @return 分摊快照列表；无快照/归档历史单返回三字段为 null
     */
    List<OrderCouponShareResDTO> queryCouponShare(List<Long> orderIds);

    Orders queryById(Long id);

    /**
     * 根据订单id查询
     *
     * @param id 订单id
     * @return 订单详情
     */
    OrderResDTO getDetail(Long id);

    /**
     * 订单信息聚合
     *
     * @param id 订单id
     * @return 订单详情
     */
    OperationOrdersDetailResDTO aggregation(Long id);

    /**
     * 取消订单
     *
     * @param orderCancelDTO 取消订单模型
     */
    void cancel(OrderCancelDTO orderCancelDTO);



    /**
     * 用户端-订单删除（隐藏）
     *
     * @param id       订单id
     * @param userType 用户类型
     * @param userId   用户id
     */
    void hide(Long id, Integer userType, Long userId);

    /**
     * 管理端 - 分页查询
     *
     * @param orderPageQueryReqDTO 分页查询条件
     * @return 分页结果
     */
    PageResult<OrderSimpleResDTO> operationPageQuery(OrderPageQueryReqDTO orderPageQueryReqDTO);

    /**
     * 滚动分页查询
     *
     * @param currentUserId 当前用户id
     * @param ordersStatus  订单状态，0：待支付，100：派单中，200：待服务，300：服务中 500：订单完成，600：已取消，700：已关闭
     * @param sortBy        排序字段
     * @return 订单列表
     */
    List<OrderSimpleResDTO> consumerQueryList(Long currentUserId, Integer ordersStatus, Long sortBy);


    /**
     * 用户端-订单显示状态设置
     *
     * @param id            订单id
     * @param displayStatus 用户端是否展示，1：展示，0：隐藏
     */
    void displaySetting(Long id, Integer displayStatus);


    /**
     * 管理端 - 分页查询订单id列表
     *
     * @param orderPageQueryReqDTO 分页查询模型
     * @return 分页结果
     */
    Page<Long> operationPageQueryOrdersIdList(OrderPageQueryReqDTO orderPageQueryReqDTO);

    /**
     * 根据订单id列表查询并排序
     *
     * @param orderPageQueryReqDTO 订单分页查询请求
     * @return 订单列表
     */
    List<Orders> queryAndSortOrdersListByIds(OrderPageQueryReqDTO orderPageQueryReqDTO);



    /**
     * 查询超过评价时间的订单
     *
     * @param count 订单数量
     * @return 订单列表
     */
    List<Orders> queryOverTimeEvaluateOrdersList(Integer count);

    /**
     * 订单评价
     *
     * @param ordersId 订单id
     */
    void evaluationOrder(Long ordersId);

    /**
     * 查询派单超时的订单
     *
     * @param count 订单数量
     * @return 订单列表
     */
    List<Orders> queryDispatchOverTimeOrdersList(Integer count);

    /**
     * 异常订单池分页：派单连续失败转人工（isTransferManual=1）的订单
     *
     * @param reqDTO 分页查询条件
     * @return 异常订单分页
     */
    PageResult<ExceptionOrderResDTO> exceptionPage(ExceptionOrderPageReqDTO reqDTO);

    /**
     * 异常池重新派单：复位转人工标记、清理失败计数与已派名单，重新放回派单 ZSet
     *
     * @param ordersId 订单id
     */
    void redispatch(Long ordersId);

    /**
     * 统计用户进行中订单数量（状态：0 待支付、100 派单中、200 待服务、300 服务中），账号注销前置校验
     *
     * @param userId 用户id
     * @return 进行中订单数量
     */
    Integer countInProgressByUserId(Long userId);

    /**
     * 运营看板超时订单计数：派单超时 + 服务超时（仅提醒，不自动取消/记违约）。
     *
     * @return 超时订单计数
     */
    OperationOverTimeCountResDTO countOverTime();

    /**
     * 运营看板首页汇总（OP-DASH-001）：今日订单量/成交额/待接单/超时/待审核认证/退款失败/活跃服务者/差评待处理。
     *
     * @return 看板汇总
     */
    OperationDashboardSummaryResDTO dashboardSummary();

    /**
     * 运营人工指派服务者/机构：复用抢单核心校验与扣库存链路
     *
     * @param reqDTO 指派入参
     */
    void assign(OrderAssignReqDTO reqDTO);
}
