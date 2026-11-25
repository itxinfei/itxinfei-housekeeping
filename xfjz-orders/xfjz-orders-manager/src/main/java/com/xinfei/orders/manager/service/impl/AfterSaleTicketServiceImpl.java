package com.xinfei.orders.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.xinfei.api.foundations.SysConfigApi;
import com.xinfei.common.expcetions.BadRequestException;
import com.xinfei.common.expcetions.ForbiddenOperationException;
import com.xinfei.common.model.PageResult;
import com.xinfei.api.trade.InsuranceApi;
import com.xinfei.api.trade.dto.response.InsuranceResDTO;
import com.xinfei.common.utils.IdUtils;
import com.xinfei.common.utils.JsonUtils;
import com.xinfei.orders.base.enums.AfterSaleCloseResultEnum;
import com.xinfei.orders.base.enums.AfterSaleSourceEnum;
import com.xinfei.orders.base.enums.AfterSaleStatusEnum;
import com.xinfei.orders.base.enums.AfterSaleTypeEnum;
import com.xinfei.orders.base.enums.OrderStatusEnum;
import com.xinfei.orders.base.enums.ServeStatusEnum;
import com.xinfei.orders.base.mapper.AfterSaleTicketMapper;
import com.xinfei.orders.base.mapper.OrdersMapper;
import com.xinfei.orders.base.mapper.OrdersServeMapper;
import com.xinfei.orders.base.model.domain.AfterSaleTicket;
import com.xinfei.orders.base.model.domain.Orders;
import com.xinfei.orders.base.model.domain.OrdersServe;
import com.xinfei.orders.manager.model.dto.request.AfterSaleCreateReqDTO;
import com.xinfei.orders.manager.model.dto.request.AfterSalePageQueryReqDTO;
import com.xinfei.orders.manager.model.dto.request.AfterSaleReportReqDTO;
import com.xinfei.orders.manager.model.dto.request.AfterSaleReplyReqDTO;
import com.xinfei.orders.manager.model.dto.request.AfterSaleResolveReqDTO;
import com.xinfei.orders.manager.model.dto.request.AfterSaleSupplementReqDTO;
import com.xinfei.orders.manager.model.dto.response.AfterSaleTicketResDTO;
import com.xinfei.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.xinfei.orders.manager.service.IAfterSaleTicketService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * 售后工单实现（需求文档 26 §2）
 * <p>关键不变量：同一订单 + 同一类型同时最多一张未结案工单，由数据库唯一键 uk_orders_type_open 兜底。</p>
 *
 * @author itxinfei
 * @since 2026-11-24
 */
@Slf4j
@Service
public class AfterSaleTicketServiceImpl extends ServiceImpl<AfterSaleTicketMapper, AfterSaleTicket>
        implements IAfterSaleTicketService {

    /** 工单号日序列 */
    private static final String TICKET_NO_KEY = "after_sale:ticket:no:";

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** 未结案标记值：未结案时为 1，结案后写本行 id */
    private static final Long OPEN_FLAG = 1L;

    /** 兼容历史脏数据：500 字以内按普通工单处理 */
    private static final int MAX_CONTENT_LENGTH = 1000;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private InsuranceApi insuranceApi;

    @Resource
    private OrdersServeMapper ordersServeMapper;

    @Resource
    private SysConfigApi sysConfigApi;

    @Resource
    private RedisTemplate<String, Long> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleTicketSimpleResDTO createConsumerTicket(AfterSaleCreateReqDTO reqDTO, Long userId) {
        Orders orders = ordersMapper.selectById(reqDTO.getOrdersId());
        if (orders == null) {
            throw new BadRequestException("订单不存在");
        }
        if (!userId.equals(orders.getUserId())) {
            throw new ForbiddenOperationException("非本人订单不可提交售后");
        }
        assertEnabled(orders.getCityCode());
        AfterSaleTypeEnum type = AfterSaleTypeEnum.codeOf(reqDTO.getType());
        if (type == null) {
            throw new BadRequestException("售后类型不正确");
        }
        if (OrderStatusEnum.CANCELED.getStatus().equals(orders.getOrdersStatus())
                || OrderStatusEnum.CLOSED.getStatus().equals(orders.getOrdersStatus())) {
            throw new BadRequestException("订单已取消或关闭，不能提交售后");
        }
        // 同单同类型未结案唯一：先查，冲突再靠唯一键兜底
        AfterSaleTicket exist = findOpenTicket(reqDTO.getOrdersId(), reqDTO.getType());
        if (exist != null) {
            return toSimple(exist);
        }

        AfterSaleTicket ticket = new AfterSaleTicket()
                .setId(IdUtils.getSnowflakeNextId())
                .setTicketNo(nextTicketNo())
                .setOrdersId(orders.getId())
                .setUserId(orders.getUserId())
                .setServeProviderId(null)
                .setServeProviderType(null)
                .setCityCode(orders.getCityCode())
                .setSource(AfterSaleSourceEnum.CONSUMER.getSource())
                .setType(reqDTO.getType())
                .setStatus(AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .setPriority(resolvePriority(type, orders, orders.getCityCode()))
                .setTitle(type.getDesc() + "-" + (orders.getServeItemName() == null ? "服务订单" : orders.getServeItemName()))
                .setContent(truncate(reqDTO.getContent()))
                .setImageUrls(toJson(reqDTO.getImageUrls()))
                .setExpectType(reqDTO.getExpectType())
                .setOpenFlag(OPEN_FLAG)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());

        try {
            save(ticket);
        } catch (DuplicateKeyException e) {
            // 并发重复建单：返回已存在工单，不抛错
            AfterSaleTicket concurrent = findOpenTicket(reqDTO.getOrdersId(), reqDTO.getType());
            if (concurrent == null) {
                throw e;
            }
            return toSimple(concurrent);
        }
        return toSimple(ticket);
    }

    @Override
    public PageResult<AfterSaleTicketSimpleResDTO> pageForConsumer(Long userId, AfterSalePageQueryReqDTO reqDTO) {
        long total = lambdaQuery()
                .eq(AfterSaleTicket::getUserId, userId)
                .eq(reqDTO.getStatus() != null, AfterSaleTicket::getStatus, reqDTO.getStatus())
                .eq(reqDTO.getType() != null, AfterSaleTicket::getType, reqDTO.getType())
                .count();
        List<AfterSaleTicket> records = lambdaQuery()
                .eq(AfterSaleTicket::getUserId, userId)
                .eq(reqDTO.getStatus() != null, AfterSaleTicket::getStatus, reqDTO.getStatus())
                .eq(reqDTO.getType() != null, AfterSaleTicket::getType, reqDTO.getType())
                .orderByDesc(AfterSaleTicket::getCreateTime)
                .last(limitSql(reqDTO))
                .list();
        List<AfterSaleTicketSimpleResDTO> list = records.stream().map(this::toSimple).toList();
        return buildPage(list, total, reqDTO);
    }

    @Override
    public AfterSaleTicketResDTO detailForConsumer(Long id, Long userId) {
        AfterSaleTicket ticket = getById(id);
        if (ticket == null) {
            throw new BadRequestException("工单不存在");
        }
        if (!userId.equals(ticket.getUserId())) {
            throw new ForbiddenOperationException("无权查看他人工单");
        }
        return toDetail(ticket);
    }

    @Override
    public AfterSaleTicket createFromSystem(AfterSaleTicket ticket) {
        if (ticket.getOpenFlag() == null) {
            ticket.setOpenFlag(OPEN_FLAG);
        }
        try {
            save(ticket);
            return ticket;
        } catch (DuplicateKeyException e) {
            AfterSaleTicket exist = findOpenTicket(ticket.getOrdersId(), ticket.getType());
            if (exist == null) {
                throw e;
            }
            return exist;
        }
    }

    @Override
    public AfterSaleTicketResDTO detailForOperation(Long id) {
        AfterSaleTicket ticket = getById(id);
        if (ticket == null) {
            throw new BadRequestException("工单不存在");
        }
        return toDetail(ticket);
    }

    @Override
    public AfterSaleTicket queryById(Long id) {
        return id == null ? null : getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void supplement(Long id, Long userId, AfterSaleSupplementReqDTO reqDTO) {
        AfterSaleTicket ticket = requireOwnTicket(id, userId);
        if (!AfterSaleStatusEnum.WAIT_SUPPLY.equals(ticket.getStatus())) {
            throw new BadRequestException("当前状态不可补充材料");
        }
        String mergedContent = ticket.getContent() + " | 客户补充：" + reqDTO.getContent();
        String mergedImages = mergeImages(ticket.getImageUrls(), reqDTO.getImageUrls());
        boolean updated = lambdaUpdate()
                .eq(AfterSaleTicket::getId, id)
                .eq(AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .set(AfterSaleTicket::getContent, truncate(mergedContent))
                .set(AfterSaleTicket::getImageUrls, mergedImages)
                .set(AfterSaleTicket::getStatus, AfterSaleStatusEnum.PROCESSING.getStatus())
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new BadRequestException("工单状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, Long userId) {
        AfterSaleTicket ticket = requireOwnTicket(id, userId);
        if (!AfterSaleStatusEnum.WAIT_ACCEPT.equals(ticket.getStatus())) {
            throw new BadRequestException("工单已受理，不可撤回");
        }
        boolean updated = lambdaUpdate()
                .eq(AfterSaleTicket::getId, id)
                .eq(AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .set(AfterSaleTicket::getStatus, AfterSaleStatusEnum.CLOSED.getStatus())
                .set(AfterSaleTicket::getOpenFlag, id)
                .set(AfterSaleTicket::getClosedAt, LocalDateTime.now())
                .set(AfterSaleTicket::getHandlerNote, "客户撤回")
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new BadRequestException("工单状态已变化，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleTicketSimpleResDTO reportByWorker(AfterSaleReportReqDTO reqDTO, Long serveProviderId) {
        OrdersServe ordersServe = ordersServeMapper.selectById(reqDTO.getOrdersServeId());
        if (ordersServe == null) {
            throw new BadRequestException("服务单不存在");
        }
        if (!serveProviderId.equals(ordersServe.getServeProviderId())) {
            throw new ForbiddenOperationException("非本人服务单不可上报");
        }
        if (!ServeStatusEnum.SERVING.equals(ordersServe.getServeStatus())) {
            throw new BadRequestException("服务单不在服务中，无需上报");
        }
        assertEnabled(ordersServe.getCityCode());
        AfterSaleTypeEnum type = AfterSaleTypeEnum.codeOf(reqDTO.getType());
        if (type == null) {
            throw new BadRequestException("异常类型不正确");
        }
        AfterSaleTicket exist = findOpenTicket(ordersServe.getOrdersId(), reqDTO.getType());
        if (exist != null) {
            return toSimple(exist);
        }
        // 防刷：服务者每月上报上限，超限转运营电话处理
        int limit = cfgInt("afterSale.workerReportLimitPerMonth", ordersServe.getCityCode(), 5);
        long monthCount = lambdaQuery()
                .eq(AfterSaleTicket::getServeProviderId, serveProviderId)
                .eq(AfterSaleTicket::getSource, AfterSaleSourceEnum.WORKER.getSource())
                .ge(AfterSaleTicket::getCreateTime, LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay())
                .count();
        if (monthCount >= limit) {
            throw new BadRequestException("本月上报次数已达上限，请联系运营处理");
        }

        AfterSaleTicket ticket = new AfterSaleTicket()
                .setId(IdUtils.getSnowflakeNextId())
                .setTicketNo(nextTicketNo())
                .setOrdersId(ordersServe.getOrdersId())
                .setOrdersServeId(ordersServe.getId())
                .setUserId(ordersServe.getUserId())
                .setServeProviderId(serveProviderId)
                .setServeProviderType(ordersServe.getServeProviderType())
                .setCityCode(ordersServe.getCityCode())
                .setSource(AfterSaleSourceEnum.WORKER.getSource())
                .setType(reqDTO.getType())
                .setStatus(AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .setPriority(type == AfterSaleTypeEnum.DAMAGE ? 2 : 0)
                .setTitle(type.getDesc() + "-服务者上报")
                .setContent(truncate(reqDTO.getContent()))
                .setImageUrls(toJson(reqDTO.getImageUrls()))
                .setOpenFlag(OPEN_FLAG)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        try {
            save(ticket);
        } catch (DuplicateKeyException e) {
            AfterSaleTicket concurrent = findOpenTicket(ordersServe.getOrdersId(), reqDTO.getType());
            if (concurrent == null) {
                throw e;
            }
            return toSimple(concurrent);
        }
        return toSimple(ticket);
    }

    @Override
    public PageResult<AfterSaleTicketSimpleResDTO> pageForOperation(AfterSalePageQueryReqDTO reqDTO) {
        int firstResponseHours = cfgInt("afterSale.slaFirstResponseHours", reqDTO.getCityCode(), 24);
        LocalDateTime slaDeadline = LocalDateTime.now().minusHours(firstResponseHours);
        boolean overdue = Boolean.TRUE.equals(reqDTO.getOverdueOnly());
        long total = lambdaQuery()
                .eq(reqDTO.getStatus() != null, AfterSaleTicket::getStatus, reqDTO.getStatus())
                .eq(reqDTO.getType() != null, AfterSaleTicket::getType, reqDTO.getType())
                .eq(StringUtils.hasText(reqDTO.getCityCode()), AfterSaleTicket::getCityCode, reqDTO.getCityCode())
                .eq(overdue, AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .isNull(overdue, AfterSaleTicket::getFirstResponseAt)
                .lt(overdue, AfterSaleTicket::getCreateTime, slaDeadline)
                .count();
        List<AfterSaleTicket> records = lambdaQuery()
                .eq(reqDTO.getStatus() != null, AfterSaleTicket::getStatus, reqDTO.getStatus())
                .eq(reqDTO.getType() != null, AfterSaleTicket::getType, reqDTO.getType())
                .eq(StringUtils.hasText(reqDTO.getCityCode()), AfterSaleTicket::getCityCode, reqDTO.getCityCode())
                .eq(overdue, AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .isNull(overdue, AfterSaleTicket::getFirstResponseAt)
                .lt(overdue, AfterSaleTicket::getCreateTime, slaDeadline)
                .orderByDesc(AfterSaleTicket::getPriority)
                .orderByAsc(AfterSaleTicket::getCreateTime)
                .last(limitSql(reqDTO))
                .list();
        List<AfterSaleTicketSimpleResDTO> list = records.stream().map(this::toSimple).toList();
        return buildPage(list, total, reqDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void accept(Long id, Long handlerId, String handlerName) {
        boolean updated = lambdaUpdate()
                .eq(AfterSaleTicket::getId, id)
                .eq(AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .set(AfterSaleTicket::getStatus, AfterSaleStatusEnum.PROCESSING.getStatus())
                .set(AfterSaleTicket::getHandlerId, handlerId)
                .set(AfterSaleTicket::getHandlerName, handlerName)
                .set(AfterSaleTicket::getFirstResponseAt, LocalDateTime.now())
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new BadRequestException("工单不存在或已被他人受理");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long id, AfterSaleReplyReqDTO reqDTO, Long handlerId, String handlerName) {
        int targetStatus = Boolean.TRUE.equals(reqDTO.getNeedSupplement())
                ? AfterSaleStatusEnum.WAIT_SUPPLY.getStatus()
                : AfterSaleStatusEnum.PROCESSING.getStatus();
        boolean updated = lambdaUpdate()
                .eq(AfterSaleTicket::getId, id)
                .in(AfterSaleTicket::getStatus, AfterSaleStatusEnum.PROCESSING.getStatus(), AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .set(AfterSaleTicket::getHandlerNote, truncate(reqDTO.getNote()))
                .set(AfterSaleTicket::getStatus, targetStatus)
                .set(AfterSaleTicket::getHandlerId, handlerId)
                .set(AfterSaleTicket::getHandlerName, handlerName)
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new BadRequestException("工单不存在或当前状态不可回复");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resolve(Long id, AfterSaleResolveReqDTO reqDTO, Long handlerId, String handlerName) {
        AfterSaleCloseResultEnum closeResult = AfterSaleCloseResultEnum.codeOf(reqDTO.getCloseResult());
        if (closeResult == null) {
            throw new BadRequestException("结案结论不正确");
        }
        if (closeResult == AfterSaleCloseResultEnum.REFUND && !StringUtils.hasText(reqDTO.getRefundNo())) {
            throw new BadRequestException("请先在交易侧完成退款并填退款单号");
        }
        if (closeResult == AfterSaleCloseResultEnum.COMPENSATE
                && (reqDTO.getCompensateAmount() == null || reqDTO.getCompensateAmount().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new BadRequestException("补偿金额必须大于 0");
        }
        AfterSaleTicket ticket = getById(id);
        if (ticket == null) {
            throw new BadRequestException("工单不存在");
        }
        // 走保险：必须已有生效保障，否则先补偿再结案（需求文档 26 §3.3）
        InsuranceResDTO insurance = null;
        if (closeResult == AfterSaleCloseResultEnum.INSURANCE) {
            insurance = insuranceApi.get(ticket.getOrdersId());
            if (insurance == null || !Integer.valueOf(1).equals(insurance.getStatus())) {
                throw new BadRequestException("该订单没有生效中的保障，不能走保险结案");
            }
        }
        boolean updated = lambdaUpdate()
                .eq(AfterSaleTicket::getId, id)
                .in(AfterSaleTicket::getStatus, AfterSaleStatusEnum.PROCESSING.getStatus(), AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .set(AfterSaleTicket::getStatus, AfterSaleStatusEnum.RESOLVED.getStatus())
                .set(AfterSaleTicket::getCloseResult, reqDTO.getCloseResult())
                .set(AfterSaleTicket::getCompensateAmount, reqDTO.getCompensateAmount())
                .set(AfterSaleTicket::getRefundNo, reqDTO.getRefundNo())
                .set(AfterSaleTicket::getHandlerNote, truncate(reqDTO.getRemark()))
                .set(AfterSaleTicket::getHandlerId, handlerId)
                .set(AfterSaleTicket::getHandlerName, handlerName)
                .set(AfterSaleTicket::getClosedAt, LocalDateTime.now())
                .set(AfterSaleTicket::getOpenFlag, id)
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (!updated) {
            throw new BadRequestException("工单不存在或当前状态不可结案");
        }
        if (closeResult == AfterSaleCloseResultEnum.INSURANCE && insurance != null) {
            try {
                InsuranceResDTO claimed = insuranceApi.claim(ticket.getOrdersId());
                lambdaUpdate()
                        .eq(AfterSaleTicket::getId, id)
                        .set(AfterSaleTicket::getInsurancePolicyNo, claimed == null ? null : claimed.getPolicyNo())
                        .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                        .update();
            } catch (Exception e) {
                log.error("工单 {} 标记走保险后理赔状态回写失败，需人工兜底", id, e);
            }
        }
    }

    @Override
    public int scanSla() {
        int firstResponseHours = cfgInt("afterSale.slaFirstResponseHours", null, 24);
        int supplementExpireDays = cfgInt("afterSale.supplementExpireDays", null, 7);
        LocalDateTime slaDeadline = LocalDateTime.now().minusHours(firstResponseHours);
        LocalDateTime supplementDeadline = LocalDateTime.now().minusDays(supplementExpireDays);

        // 1.超首响：优先级 +1，封顶 2（不自动罚款，避免误伤服务者）
        boolean escalate = lambdaUpdate()
                .eq(AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .isNull(AfterSaleTicket::getFirstResponseAt)
                .lt(AfterSaleTicket::getCreateTime, slaDeadline)
                .lt(AfterSaleTicket::getPriority, 2)
                .setSql("priority = priority + 1")
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        // 2.待补充超时：自动关闭并释放唯一名额（open_flag 写本行 id）
        boolean closeStale = lambdaUpdate()
                .eq(AfterSaleTicket::getStatus, AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .lt(AfterSaleTicket::getUpdateTime, supplementDeadline)
                .setSql("status = 4, open_flag = id, closed_at = now()")
                .set(AfterSaleTicket::getUpdateTime, LocalDateTime.now())
                .update();
        if (escalate || closeStale) {
            log.info("售后工单 SLA 扫描完成：超首响升级={}，补充超时关闭={}", escalate, closeStale);
            return 1;
        }
        return 0;
    }

    @Override
    public String findBlockingTicketNo(Long ordersId) {
        List<AfterSaleTicket> list = lambdaQuery()
                .eq(AfterSaleTicket::getOrdersId, ordersId)
                .in(AfterSaleTicket::getType, AfterSaleTypeEnum.DAMAGE.getType(), AfterSaleTypeEnum.QUALITY.getType())
                .in(AfterSaleTicket::getStatus,
                        AfterSaleStatusEnum.WAIT_ACCEPT.getStatus(),
                        AfterSaleStatusEnum.PROCESSING.getStatus(),
                        AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .last("limit 1")
                .list();
        return list.isEmpty() ? null : list.get(0).getTicketNo();
    }

    private AfterSaleTicket findOpenTicket(Long ordersId, Integer type) {
        List<AfterSaleTicket> list = lambdaQuery()
                .eq(AfterSaleTicket::getOrdersId, ordersId)
                .eq(AfterSaleTicket::getType, type)
                .in(AfterSaleTicket::getStatus,
                        AfterSaleStatusEnum.WAIT_ACCEPT.getStatus(),
                        AfterSaleStatusEnum.PROCESSING.getStatus(),
                        AfterSaleStatusEnum.WAIT_SUPPLY.getStatus())
                .last("limit 1")
                .list();
        return list.isEmpty() ? null : list.get(0);
    }

    private AfterSaleTicket requireOwnTicket(Long id, Long userId) {
        AfterSaleTicket ticket = getById(id);
        if (ticket == null) {
            throw new BadRequestException("工单不存在");
        }
        if (!userId.equals(ticket.getUserId())) {
            throw new ForbiddenOperationException("无权操作他人工单");
        }
        return ticket;
    }

    private int resolvePriority(AfterSaleTypeEnum type, Orders orders, String cityCode) {
        if (type != AfterSaleTypeEnum.DAMAGE) {
            return 0;
        }
        BigDecimal majorAmount = cfgDecimal("afterSale.majorAmount", cityCode, new BigDecimal("500"));
        BigDecimal paid = orders.getRealPayAmount() == null ? BigDecimal.ZERO : orders.getRealPayAmount();
        return paid.compareTo(majorAmount) > 0 ? 2 : 1;
    }

    private void assertEnabled(String cityCode) {
        if (!cfgBool("afterSale.enabled", cityCode, true)) {
            throw new BadRequestException("售后工单暂未开放");
        }
    }

    private String nextTicketNo() {
        String day = LocalDateTime.now().format(DAY_FORMAT);
        Long seq = redisTemplate.opsForValue().increment(TICKET_NO_KEY + day, 1);
        long value = seq == null ? 1L : seq % 1000000L;
        return "AS" + day + String.format("%06d", value);
    }

    private String limitSql(AfterSalePageQueryReqDTO reqDTO) {
        long offset = (reqDTO.validPageNo() - 1) * reqDTO.validPageSize();
        return "limit " + offset + "," + reqDTO.validPageSize();
    }

    private <T> PageResult<T> buildPage(List<T> records, long total, AfterSalePageQueryReqDTO reqDTO) {
        long size = reqDTO.validPageSize();
        long pages = total == 0 ? 0 : (total + size - 1) / size;
        return PageResult.<T>builder().total(total).pages(pages).list(records).build();
    }

    private AfterSaleTicketSimpleResDTO toSimple(AfterSaleTicket ticket) {
        AfterSaleTypeEnum type = AfterSaleTypeEnum.codeOf(ticket.getType());
        AfterSaleStatusEnum status = AfterSaleStatusEnum.codeOf(ticket.getStatus());
        return AfterSaleTicketSimpleResDTO.builder()
                .id(ticket.getId())
                .ticketNo(ticket.getTicketNo())
                .ordersId(ticket.getOrdersId())
                .ordersCode(ticket.getOrdersCode())
                .type(ticket.getType())
                .typeDesc(type == null ? null : type.getDesc())
                .status(ticket.getStatus())
                .statusDesc(status == null ? null : status.getDesc())
                .title(ticket.getTitle())
                .createTime(ticket.getCreateTime())
                .build();
    }

    private AfterSaleTicketResDTO toDetail(AfterSaleTicket ticket) {
        AfterSaleTicketResDTO dto = BeanUtil.toBean(ticket, AfterSaleTicketResDTO.class);
        AfterSaleTypeEnum type = AfterSaleTypeEnum.codeOf(ticket.getType());
        AfterSaleStatusEnum status = AfterSaleStatusEnum.codeOf(ticket.getStatus());
        dto.setTypeDesc(type == null ? null : type.getDesc());
        dto.setStatusDesc(status == null ? null : status.getDesc());
        dto.setImageUrls(parseImages(ticket.getImageUrls()));
        dto.setCancelable(AfterSaleStatusEnum.WAIT_ACCEPT.equals(ticket.getStatus()));
        dto.setSupplementable(AfterSaleStatusEnum.WAIT_SUPPLY.equals(ticket.getStatus()));
        return dto;
    }

    private List<String> parseImages(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        return JsonUtils.parseArray(json).toList(String.class);
    }

    private String toJson(List<String> images) {
        return images == null || images.isEmpty() ? null : JsonUtils.toJsonStr(images);
    }

    private String mergeImages(String existJson, List<String> newImages) {
        List<String> merged = new java.util.ArrayList<>(parseImages(existJson));
        if (newImages != null) {
            for (String image : newImages) {
                if (!merged.contains(image) && merged.size() < 6) {
                    merged.add(image);
                }
            }
        }
        return merged.isEmpty() ? null : JsonUtils.toJsonStr(merged);
    }

    private String truncate(String content) {
        if (content == null) {
            return null;
        }
        return content.length() <= MAX_CONTENT_LENGTH ? content : content.substring(0, MAX_CONTENT_LENGTH);
    }

    private String cfg(String key, String cityCode) {
        try {
            return sysConfigApi.get(key, cityCode);
        } catch (Exception e) {
            log.warn("读取参数 {} 失败，使用兜底值：{}", key, e.getMessage());
            return null;
        }
    }

    private int cfgInt(String key, String cityCode, int defaultValue) {
        String value = cfg(key, cityCode);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private boolean cfgBool(String key, String cityCode, boolean defaultValue) {
        String value = cfg(key, cityCode);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }

    private BigDecimal cfgDecimal(String key, String cityCode, BigDecimal defaultValue) {
        String value = cfg(key, cityCode);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
