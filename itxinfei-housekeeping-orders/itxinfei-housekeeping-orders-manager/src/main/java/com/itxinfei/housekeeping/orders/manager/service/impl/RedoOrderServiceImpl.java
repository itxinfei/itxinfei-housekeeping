package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.itxinfei.housekeeping.api.customer.ServeProviderApi;
import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderResDTO;
import com.itxinfei.housekeeping.api.foundations.SysConfigApi;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.utils.DateUtils;
import com.itxinfei.housekeeping.orders.base.config.OrderStateMachine;
import com.itxinfei.housekeeping.orders.base.constants.OrdersOriginType;
import com.itxinfei.housekeeping.orders.base.enums.OrderPayStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusChangeEventEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.ServeStatusEnum;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderSnapshotDTO;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;
import com.itxinfei.housekeeping.orders.manager.service.IRedoOrderService;
import com.itxinfei.housekeeping.orders.manager.service.IServeProviderSyncService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 不满意重做单实现（需求文档 26 §4.3 REDO）
 * <p>
 * 重做不新建商品也不改服务单主键模型：0 元订单自己就是一张正常订单，
 * 服务单 id 仍等于订单 id，派单、打卡、完工、售后、结算等既有链路零改动。
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Slf4j
@Service
public class RedoOrderServiceImpl implements IRedoOrderService {

    /** 交易渠道标记：重做单免支付，非真实渠道 */
    private static final String REDO_TRADING_CHANNEL = "REDO";

    @Resource
    private IOrdersCreateService ordersCreateService;

    @Resource
    private IOrdersServeManagerService ordersServeManagerService;

    @Resource
    private IServeProviderSyncService serveProviderSyncService;

    @Resource
    private OrderStateMachine orderStateMachine;

    @Resource
    private SysConfigApi sysConfigApi;

    @Resource
    private ServeProviderApi serveProviderApi;

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public Long createRedoOrder(Orders origin, OrdersServe originServe, Long ticketId) {
        // 1.原服务者必须还挂在平台上，否则直派无人接，转人工处理
        ServeProviderResDTO provider = serveProviderApi.getDetail(originServe.getServeProviderId());
        if (provider == null) {
            throw new BadRequestException("原服务者已不在平台，重做请转人工处理");
        }

        // 2.组装 0 元订单：沿用原单的服务项、地址、联系人快照，金额全 0
        LocalDateTime now = LocalDateTime.now();
        int delayDays = cfgInt("promise.redoDelayDays", origin.getCityCode(), 1);
        LocalDateTime redoServeStartTime = now.plusDays(delayDays).withSecond(0).withNano(0);

        Orders redo = new Orders()
                .setId(ordersCreateService.nextOrdersId())
                .setUserId(origin.getUserId())
                .setOrdersStatus(OrderStatusEnum.NO_PAY.getStatus())
                .setPayStatus(OrderPayStatusEnum.NO_PAY.getStatus())
                .setServeTypeId(origin.getServeTypeId())
                .setServeTypeName(origin.getServeTypeName())
                .setServeItemId(origin.getServeItemId())
                .setServeItemName(origin.getServeItemName())
                .setServeItemImg(origin.getServeItemImg())
                .setServeId(origin.getServeId())
                .setUnit(origin.getUnit())
                .setPurNum(1)
                .setPrice(BigDecimal.ZERO)
                .setTotalAmount(BigDecimal.ZERO)
                .setDiscountAmount(BigDecimal.ZERO)
                .setRealPayAmount(BigDecimal.ZERO)
                .setCityCode(origin.getCityCode())
                .setServeAddress(origin.getServeAddress())
                .setContactsName(origin.getContactsName())
                .setContactsPhone(origin.getContactsPhone())
                .setLon(origin.getLon())
                .setLat(origin.getLat())
                .setServeStartTime(redoServeStartTime)
                .setDisplay(1);
        // sort_by 只用于列表排序：预约时间戳 + 订单id 后 5 位
        redo.setSortBy(DateUtils.toEpochMilli(redoServeStartTime) + redo.getId() % 100000);

        // 3.落单并启动状态机（NO_PAY）
        ordersCreateService.add(redo);

        // 4.免支付：直接推 PAYED（NO_PAY → DISPATCHING），交易渠道标记 REDO，无第三方单号
        OrderSnapshotDTO paySnapshot = OrderSnapshotDTO.builder()
                .id(redo.getId())
                .userId(redo.getUserId())
                .payTime(now)
                .payStatus(OrderPayStatusEnum.PAY_SUCCESS.getStatus())
                .tradingChannel(REDO_TRADING_CHANNEL)
                .thirdOrderId(REDO_TRADING_CHANNEL + "-" + redo.getId())
                .build();
        orderStateMachine.changeStatus(redo.getUserId(), String.valueOf(redo.getId()), OrderStatusChangeEventEnum.PAYED, paySnapshot);

        // 5.生成服务单并直派原服务者；服务单 id 仍等于订单 id（全仓一单一行的既有约定）
        OrdersServe serve = new OrdersServe()
                .setId(redo.getId())
                .setUserId(redo.getUserId())
                .setServeProviderId(originServe.getServeProviderId())
                .setServeProviderType(originServe.getServeProviderType())
                .setInstitutionStaffId(originServe.getInstitutionStaffId())
                .setOrdersId(redo.getId())
                .setOrdersOriginType(OrdersOriginType.DISPATCH)
                .setCityCode(redo.getCityCode())
                .setServeTypeId(redo.getServeTypeId())
                .setServeItemId(redo.getServeItemId())
                .setServeItemImg(redo.getServeItemImg())
                .setServeStartTime(redo.getServeStartTime())
                .setServeStatus(UserType.INSTITUTION == (originServe.getServeProviderType() == null ? 0 : originServe.getServeProviderType())
                        ? ServeStatusEnum.NO_ALLOCATION.getStatus()
                        : ServeStatusEnum.NO_SERVED.getStatus())
                .setSettlementStatus(0)
                .setOrdersAmount(BigDecimal.ZERO)
                .setPurNum(1)
                .setSortBy(redo.getSortBy())
                .setDisplay(1)
                .setCreateTime(now)
                .setUpdateTime(now);
        if (!ordersServeManagerService.save(serve)) {
            throw new BadRequestException("重做服务单生成失败");
        }

        // 6.状态机推 DISPATCH（DISPATCHING → NO_SERVE），客户侧直接看到"待服务"
        orderStateMachine.changeStatus(redo.getUserId(), String.valueOf(redo.getId()), OrderStatusChangeEventEnum.DISPATCH);

        // 7.刷新服务者的排期与接单数缓存
        try {
            serveProviderSyncService.countServeTimesAndAcceptanceNum(serve.getServeProviderId(), serve.getServeProviderType());
        } catch (Exception e) {
            log.warn("重做单刷新服务者排期失败 serveProviderId={}", serve.getServeProviderId(), e);
        }

        log.info("重做单已生成 redoOrderId={} originOrdersId={} ticketId={} serveProviderId={} serveStartTime={}",
                redo.getId(), origin.getId(), ticketId, serve.getServeProviderId(), redoServeStartTime);
        return redo.getId();
    }

    private int cfgInt(String key, String cityCode, int defaultValue) {
        try {
            String value = sysConfigApi.get(key, cityCode);
            if (!StringUtils.hasText(value)) {
                return defaultValue;
            }
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            log.warn("读取参数 {} 失败，使用兜底值 {}", key, defaultValue, e);
            return defaultValue;
        }
    }
}
