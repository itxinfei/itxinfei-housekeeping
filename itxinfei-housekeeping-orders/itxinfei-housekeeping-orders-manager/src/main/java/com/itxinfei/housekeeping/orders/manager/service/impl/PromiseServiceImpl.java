package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.api.market.CouponApi;
import com.itxinfei.housekeeping.api.market.dto.request.CompensationCouponReqDTO;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.utils.IdUtils;
import com.itxinfei.housekeeping.orders.base.enums.AfterSaleSourceEnum;
import com.itxinfei.housekeeping.orders.base.enums.AfterSaleStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.AfterSaleTypeEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.PromiseCodeEnum;
import com.itxinfei.housekeeping.orders.base.enums.PromiseCompensateTypeEnum;
import com.itxinfei.housekeeping.orders.base.enums.PromiseStateEnum;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersMapper;
import com.itxinfei.housekeeping.orders.base.mapper.PromiseRecordMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.AfterSaleTicket;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.base.model.domain.PromiseRecord;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.ServeStartReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IAfterSaleTicketService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;
import com.itxinfei.housekeeping.orders.manager.service.IPromiseService;
import com.itxinfei.housekeeping.orders.manager.service.IRedoOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务承诺实现（需求文档 26 §4）
 * <p>不变量：同一订单同一承诺只兑现一次，由 promise_record 唯一键 uk_orders_code 兜底。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Slf4j
@Service
public class PromiseServiceImpl extends ServiceImpl<PromiseRecordMapper, PromiseRecord> implements IPromiseService {

    /** 打卡原因：客户改约 */
    private static final int LATE_REASON_CUSTOMER_CHANGED = 1;
    /** 打卡原因：地址错误找不到 */
    private static final int LATE_REASON_WRONG_ADDRESS = 2;
    /** 打卡原因：不可抗力 */
    private static final int LATE_REASON_FORCE_MAJEURE = 3;

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private SysConfigApi sysConfigApi;

    @Resource
    private CouponApi couponApi;

    @Resource
    private IAfterSaleTicketService afterSaleTicketService;

    @Resource
    private IRedoOrderService redoOrderService;

    @Resource
    private IOrdersServeManagerService ordersServeManagerService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void judgeLate(Orders orders, OrdersServe ordersServe, ServeStartReqDTO reqDTO, LocalDateTime actualTime) {
        if (orders == null || orders.getServeStartTime() == null || actualTime == null) {
            return;
        }
        if (!cfgBool("promise.enabled", orders.getCityCode(), true)) {
            return;
        }
        int graceMinutes = cfgInt("promise.lateGraceMinutes", orders.getCityCode(), 15);
        LocalDateTime deadLine = orders.getServeStartTime().plusMinutes(graceMinutes);
        if (!actualTime.isAfter(deadLine)) {
            return;
        }
        // 服务者举证：选了免责原因且带图，才不计迟到；否则一律按迟到（举证责任在服务者）
        if (isExcused(reqDTO)) {
            log.info("服务者举证免责，跳过超时判定 ordersId={} reason={}", orders.getId(), reqDTO.getLateReason());
            return;
        }

        long lateMinutes = Duration.between(orders.getServeStartTime(), actualTime).toMinutes();
        if (existsRecord(orders.getId(), PromiseCodeEnum.LATE)) {
            return;
        }
        int compensateType = cfgInt("promise.lateCompensateType", orders.getCityCode(), PromiseCompensateTypeEnum.COUPON.getType());
        BigDecimal compensateValue = cfgDecimal("promise.lateCompensateValue", orders.getCityCode(), new BigDecimal("20"));

        PromiseRecord record = new PromiseRecord()
                .setId(IdUtils.getSnowflakeNextId())
                .setOrdersId(orders.getId())
                .setOrdersServeId(ordersServe.getId())
                .setPromiseCode(PromiseCodeEnum.LATE.getCode())
                .setHitReason(String.format("预约%s，实到%s，迟到%d分钟",
                        orders.getServeStartTime(), actualTime, lateMinutes))
                .setHitAt(actualTime)
                .setAppointTime(orders.getServeStartTime())
                .setActualTime(actualTime)
                .setLateMinutes((int) lateMinutes)
                .setCompensateType(compensateType)
                .setCompensateValue(compensateValue)
                .setState(PromiseStateEnum.JUDGED.getState())
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        try {
            save(record);
        } catch (DuplicateKeyException e) {
            log.info("订单 {} 已存在超时兑现记录，跳过", orders.getId());
            return;
        }

        // 自动建告知工单：仅作告知与申诉入口，不占运营处理量（类型=超时，不拦截完工）
        if (cfgBool("promise.autoTicket", orders.getCityCode(), true)) {
            AfterSaleTicket ticket = new AfterSaleTicket()
                    .setId(IdUtils.getSnowflakeNextId())
                    .setTicketNo("PRM" + orders.getId() + "L")
                    .setOrdersId(orders.getId())
                    .setOrdersServeId(ordersServe.getId())
                    .setUserId(orders.getUserId())
                    .setServeProviderId(ordersServe.getServeProviderId())
                    .setServeProviderType(ordersServe.getServeProviderType())
                    .setCityCode(orders.getCityCode())
                    .setSource(AfterSaleSourceEnum.SYSTEM.getSource())
                    .setType(AfterSaleTypeEnum.LATE.getType())
                    .setStatus(AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                    .setPriority(0)
                    .setTitle("超时必赔-迟到" + lateMinutes + "分钟")
                    .setContent(record.getHitReason())
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now());
            AfterSaleTicket saved = afterSaleTicketService.createFromSystem(ticket);
            record.setTicketId(saved.getId());
            updateById(record);
        }

        fulfillCompensation(orders, record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleTicketSimpleResDTO applyRedo(Long ordersId, Long userId) {
        Orders orders = ordersMapper.selectById(ordersId);
        if (orders == null) {
            throw new BadRequestException("订单不存在");
        }
        if (!userId.equals(orders.getUserId())) {
            throw new ForbiddenOperationException("非本人订单不可申请重做");
        }
        if (OrderStatusEnum.FINISHED.getStatus().equals(orders.getOrdersStatus()) == false) {
            throw new BadRequestException("订单未完成，不能申请重做");
        }
        if (orders.getRealServeEndTime() == null) {
            throw new BadRequestException("缺少完工时间，请联系客服");
        }
        int windowDays = cfgInt("promise.redoWindowDays", orders.getCityCode(), 2);
        LocalDateTime windowEnd = orders.getRealServeEndTime().plusDays(windowDays);
        if (LocalDateTime.now().isAfter(windowEnd)) {
            throw new BadRequestException("已超过重做申请期限（完工后" + windowDays + "天内）");
        }
        int limit = cfgInt("promise.redoLimitPerOrder", orders.getCityCode(), 1);
        long count = lambdaQuery()
                .eq(PromiseRecord::getOrdersId, ordersId)
                .eq(PromiseRecord::getPromiseCode, PromiseCodeEnum.REDO.getCode())
                .count();
        if (count >= limit) {
            throw new BadRequestException("本单重做次数已用完，请联系客服处理");
        }
        // 并发重复申请：已有重做记录时直接返回原工单，不再建第二条工单
        // 不用 last("limit 1")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）
        PromiseRecord existRecord = lambdaQuery()
                .eq(PromiseRecord::getOrdersId, ordersId)
                .eq(PromiseRecord::getPromiseCode, PromiseCodeEnum.REDO.getCode())
                .list().stream().findFirst().orElse(null);
        if (existRecord != null) {
            AfterSaleTicket existTicket = afterSaleTicketService.queryById(existRecord.getTicketId());
            if (existTicket != null) {
                return toSimple(existTicket);
            }
        }

        AfterSaleTicket ticket = new AfterSaleTicket()
                .setId(IdUtils.getSnowflakeNextId())
                .setTicketNo("PRM" + ordersId + "R" + (count + 1))
                .setOrdersId(ordersId)
                .setUserId(orders.getUserId())
                .setCityCode(orders.getCityCode())
                .setSource(AfterSaleSourceEnum.CONSUMER.getSource())
                .setType(AfterSaleTypeEnum.QUALITY.getType())
                .setStatus(AfterSaleStatusEnum.WAIT_ACCEPT.getStatus())
                .setPriority(1)
                .setTitle("不满意重做申请")
                .setContent("客户于完工后申请重做（完工时间" + orders.getRealServeEndTime() + "）")
                .setExpectType(1)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        AfterSaleTicket saved = afterSaleTicketService.createFromSystem(ticket);

        // 0 元重做单：直派原服务者，失败不阻塞工单（留待运营人工处理）
        Long redoOrdersId = null;
        if (cfgBool("promise.redoAutoAssign", orders.getCityCode(), true)) {
            OrdersServe originServe = ordersServeManagerService.queryByOrdersId(ordersId);
            if (originServe == null || originServe.getServeProviderId() == null) {
                log.warn("原订单无服务单记录，重做单跳过自动派单 ordersId={}", ordersId);
            } else {
                try {
                    redoOrdersId = redoOrderService.createRedoOrder(orders, originServe, saved.getId());
                } catch (Exception e) {
                    log.error("重做单生成失败，转人工处理 ordersId={} ticketNo={}", ordersId, saved.getTicketNo(), e);
                }
            }
        }

        PromiseRecord record = new PromiseRecord()
                .setId(IdUtils.getSnowflakeNextId())
                .setOrdersId(ordersId)
                .setPromiseCode(PromiseCodeEnum.REDO.getCode())
                .setHitReason("完工后" + windowDays + "天窗口内申请重做")
                .setHitAt(LocalDateTime.now())
                .setCompensateType(PromiseCompensateTypeEnum.REDO.getType())
                .setTicketId(saved.getId())
                .setRedoOrdersId(redoOrdersId)
                .setState(PromiseStateEnum.JUDGED.getState())
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        try {
            save(record);
        } catch (DuplicateKeyException e) {
            log.info("订单 {} 已存在重做记录，返回已有工单 {}", ordersId, saved.getTicketNo());
        }
        AfterSaleTicketSimpleResDTO simple = toSimple(saved);
        simple.setRedoOrdersId(redoOrdersId);
        return simple;
    }

    private boolean isExcused(ServeStartReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getLateReason() == null || reqDTO.getLateProofImgs() == null
                || reqDTO.getLateProofImgs().isEmpty()) {
            return false;
        }
        int reason = reqDTO.getLateReason();
        return reason == LATE_REASON_CUSTOMER_CHANGED
                || reason == LATE_REASON_WRONG_ADDRESS
                || reason == LATE_REASON_FORCE_MAJEURE;
    }

    private boolean existsRecord(Long ordersId, PromiseCodeEnum code) {
        List<PromiseRecord> list = lambdaQuery()
                .eq(PromiseRecord::getOrdersId, ordersId)
                .eq(PromiseRecord::getPromiseCode, code.getCode())
                .list();
        return !list.isEmpty();
    }

    private AfterSaleTicketSimpleResDTO toSimple(AfterSaleTicket ticket) {
        return AfterSaleTicketSimpleResDTO.builder()
                .id(ticket.getId())
                .ticketNo(ticket.getTicketNo())
                .ordersId(ticket.getOrdersId())
                .type(ticket.getType())
                .typeDesc(AfterSaleTypeEnum.codeOf(ticket.getType()) == null ? null : AfterSaleTypeEnum.codeOf(ticket.getType()).getDesc())
                .status(ticket.getStatus())
                .statusDesc(AfterSaleStatusEnum.codeOf(ticket.getStatus()) == null ? null : AfterSaleStatusEnum.codeOf(ticket.getStatus()).getDesc())
                .title(ticket.getTitle())
                .createTime(ticket.getCreateTime())
                .build();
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

    private Long cfgLong(String key, String cityCode, Long defaultValue) {
        String value = cfg(key, cityCode);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 按补偿方式兑现承诺补偿（PRM-001）。
     * <p>券：调市场服务定向发放，成功置已发放，失败置发放失败转人工；退款/免单：支付测试模式不自动打款，
     * 保留待发放状态转运营人工兜底；重做走 applyRedo 链路，不在超时命中兑现范围。</p>
     */
    private void fulfillCompensation(Orders orders, PromiseRecord record) {
        Integer type = record.getCompensateType();
        if (PromiseCompensateTypeEnum.COUPON.getType().equals(type)) {
            grantCompensationCoupon(orders, record);
            return;
        }
        if (PromiseCompensateTypeEnum.REFUND.getType().equals(type)
                || PromiseCompensateTypeEnum.FREE.getType().equals(type)) {
            String way = PromiseCompensateTypeEnum.REFUND.getType().equals(type) ? "退款" : "免单";
            log.warn("[承诺补偿] 订单 {} 补偿方式为{}，支付测试模式不自动打款，转运营人工兜底 recordId={}",
                    orders.getId(), way, record.getId());
        }
    }

    /**
     * 定向发放补偿券：成功推进到已发放，异常置发放失败，不向上抛出阻断主流程。
     */
    private void grantCompensationCoupon(Orders orders, PromiseRecord record) {
        Long activityId = cfgLong("promise.compensateCouponActivityId", orders.getCityCode(), null);
        if (activityId == null) {
            record.setState(PromiseStateEnum.FAILED.getState());
            record.setUpdateTime(LocalDateTime.now());
            updateById(record);
            log.error("[承诺补偿] 未配置补偿活动id（promise.compensateCouponActivityId），订单 {} 券补偿置为发放失败",
                    orders.getId());
            return;
        }
        int validityDays = cfgInt("promise.couponValidityDays", orders.getCityCode(), 30);
        CompensationCouponReqDTO reqDTO = new CompensationCouponReqDTO();
        reqDTO.setUserId(orders.getUserId());
        reqDTO.setActivityId(activityId);
        reqDTO.setDiscountAmount(record.getCompensateValue());
        reqDTO.setValidityDays(validityDays);
        reqDTO.setName("超时补偿券");
        reqDTO.setOrdersId(orders.getId());
        reqDTO.setCityCode(orders.getCityCode());
        try {
            couponApi.grantCompensationCoupon(reqDTO);
            record.setState(PromiseStateEnum.ISSUED.getState());
            log.info("[承诺补偿] 券发放成功订单 {} 面额 {}", orders.getId(), record.getCompensateValue());
        } catch (Exception e) {
            record.setState(PromiseStateEnum.FAILED.getState());
            log.error("[承诺补偿] 券发放失败订单 {}，转人工补偿", orders.getId(), e);
        }
        record.setUpdateTime(LocalDateTime.now());
        updateById(record);
    }
}
