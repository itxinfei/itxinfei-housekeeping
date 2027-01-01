package com.itxinfei.housekeeping.orders.manager.service;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleCreateReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSalePageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleReportReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleReplyReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleResolveReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleSupplementReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;

/**
 * 售后工单（需求文档 26 §2）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface IAfterSaleTicketService {

    /**
     * 客户创建工单；同单同类型已有未结案工单时直接返回原工单
     */
    AfterSaleTicketSimpleResDTO createConsumerTicket(AfterSaleCreateReqDTO reqDTO, Long userId);

    /**
     * 客户工单列表
     */
    PageResult<AfterSaleTicketSimpleResDTO> pageForConsumer(Long userId, AfterSalePageQueryReqDTO reqDTO);

    /**
     * 客户工单详情，非本人不可查
     */
    AfterSaleTicketResDTO detailForConsumer(Long id, Long userId);

    /**
     * 系统侧建单（承诺判定、超时自动建单等），已存在未结案同类型工单时返回原工单
     */
    com.itxinfei.housekeeping.orders.base.model.domain.AfterSaleTicket createFromSystem(
            com.itxinfei.housekeeping.orders.base.model.domain.AfterSaleTicket ticket);

    /**
     * 运营查看工单详情
     */
    AfterSaleTicketResDTO detailForOperation(Long id);

    /**
     * 按 id 查工单原始实体（内部链路使用，不做身份校验）
     */
    com.itxinfei.housekeeping.orders.base.model.domain.AfterSaleTicket queryById(Long id);

    /**
     * 客户补充材料（仅待补充状态）
     */
    void supplement(Long id, Long userId, AfterSaleSupplementReqDTO reqDTO);

    /**
     * 客户撤回（仅待受理状态）
     */
    void cancel(Long id, Long userId);

    /**
     * 服务者现场上报
     */
    AfterSaleTicketSimpleResDTO reportByWorker(AfterSaleReportReqDTO reqDTO, Long serveProviderId);

    /**
     * 运营工单池
     */
    PageResult<AfterSaleTicketSimpleResDTO> pageForOperation(AfterSalePageQueryReqDTO reqDTO);

    /**
     * 运营受理
     */
    void accept(Long id, Long handlerId, String handlerName);

    /**
     * 运营回复/索要材料
     */
    void reply(Long id, AfterSaleReplyReqDTO reqDTO, Long handlerId, String handlerName);

    /**
     * 运营结案
     */
    void resolve(Long id, AfterSaleResolveReqDTO reqDTO, Long handlerId, String handlerName);

    /**
     * SLA 扫描：超首响升级优先级 + 待补充超时自动关闭
     *
     * @return 处理的工单数
     */
    int scanSla();

    /**
     * 查询拦截完工的未结案工单号（损坏/质量投诉），无则返回 null
     */
    String findBlockingTicketNo(Long ordersId);
}
