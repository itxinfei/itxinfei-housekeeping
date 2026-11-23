package com.xinfei.trade.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.api.orders.OrdersApi;
import com.xinfei.api.orders.OrdersServeApi;
import com.xinfei.api.orders.dto.response.OrderResDTO;
import com.xinfei.api.orders.dto.response.PendingSettleServeResDTO;
import com.xinfei.trade.config.CommissionConfigReader;
import com.xinfei.trade.enums.SettlementItemTypeEnum;
import com.xinfei.trade.enums.SettlementStatusEnum;
import com.xinfei.trade.mapper.SettlementItemMapper;
import com.xinfei.trade.mapper.SettlementMapper;
import com.xinfei.trade.model.domain.Settlement;
import com.xinfei.trade.model.domain.SettlementItem;
import com.xinfei.trade.service.SettlementService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 结算生成服务实现（Sprint4 S4-A3，GAP-SET-001）。
 *
 * <p>口径（以施工单 §4.1–4.4 为准）：
 * <ul>
 *     <li>计入：订单 500 已完成、不在退款流程、过售后窗口、未在历史结算单出现；</li>
 *     <li>gross = 原价小计（服务费原价+上门费原价+加急费+材料费），券优惠不计入 gross；</li>
 *     <li>commission = gross × commissionRate（佣金率存小数，>1 视为误配回退兜底）；net = gross − commission；</li>
 *     <li>幂等：唯一键 (subject_id, subject_type, period_start, period_end) + Redis 锁 {@code settle:{subjectId}:{period}}；</li>
 *     <li>红线：结算单汇总金额必须可由明细按 item_type 求和复算，误差 0，对不上拒绝出单并告警。</li>
 * </ul>
 * 本期"做账不做钱"：不做自动代付/提现，仅生成待确认结算单；券分摊/退款扣回/罚金/平台补贴在 A5 及后续接入。</p>
 *
 * @author itxinfei
 */
@Slf4j
@Service
public class SettlementServiceImpl implements SettlementService {

    /**
     * 扫描批次上限，避免单次拉取过大
     */
    private static final int SCAN_LIMIT = 500;

    /**
     * 订单批量校验批次大小
     */
    private static final int ORDER_BATCH_SIZE = 100;

    /**
     * 结算 Redis 锁前缀
     */
    private static final String LOCK_PREFIX = "settle:";

    /**
     * 锁等待时长（秒）
     */
    private static final long LOCK_WAIT_SECONDS = 3L;

    /**
     * 锁持有时长（秒，施工单要求 TTL 30 分钟）
     */
    private static final long LOCK_LEASE_MINUTES = 30L;

    /**
     * 金额小数位
     */
    private static final int MONEY_SCALE = 2;

    /**
     * 佣金率小数位（DDL decimal(6,4)）
     */
    private static final int RATE_SCALE = 4;

    /**
     * 订单状态：已完成
     */
    private static final int ORDER_STATUS_FINISHED = 500;

    /**
     * 退款状态：退款中
     */
    private static final int REFUND_STATUS_REFUNDING = 1;

    private static final DateTimeFormatter PERIOD_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Resource
    private SettlementMapper settlementMapper;
    @Resource
    private SettlementItemMapper settlementItemMapper;
    @Resource
    private OrdersServeApi ordersServeApi;
    @Resource
    private OrdersApi ordersApi;
    @Resource
    private CommissionConfigReader configReader;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private SettlementPersister persister;

    @Override
    public int generateSettlements() {
        if (!configReader.isSettleEnabled()) {
            log.info("结算开关关闭，本期跳过结算生成");
            return 0;
        }

        // 1.售后期截止线：完成时间早于该时间才计入
        LocalDateTime saleDeadline = LocalDateTime.now().minusDays(configReader.getAfterSaleDays());
        // 2.扫描待结算服务单（服务完成、未结算、完结时间 ≤ 截止线）
        List<PendingSettleServeResDTO> pendingList;
        try {
            pendingList = ordersServeApi.listPendingSettle(saleDeadline, SCAN_LIMIT);
        } catch (Exception e) {
            log.error("扫描待结算服务单失败，本期跳过", e);
            return 0;
        }
        if (CollUtil.isEmpty(pendingList)) {
            log.info("无待结算服务单");
            return 0;
        }

        // 3.批量回查订单，过滤：已完成 + 不在退款流程；gross 以订单原价小计为准，缺失时回退服务单金额
        Map<Long, OrderResDTO> orderMap = loadOrders(pendingList);
        List<PendingSettleServeResDTO> eligible = new ArrayList<>();
        for (PendingSettleServeResDTO serve : pendingList) {
            OrderResDTO order = orderMap.get(resolveOrderId(serve));
            if (order == null) {
                // 订单缺失（可能已归档到历史库）：不阻断本期，记录后跳过
                log.warn("结算跳过：订单查无记录 serveId={}, orderId={}", serve.getId(), serve.getOrdersId());
                continue;
            }
            if (!ObjectUtil.equal(order.getOrdersStatus(), ORDER_STATUS_FINISHED)) {
                continue;
            }
            if (ObjectUtil.equal(order.getRefundStatus(), REFUND_STATUS_REFUNDING)) {
                continue;
            }
            eligible.add(serve);
        }
        if (CollUtil.isEmpty(eligible)) {
            log.info("待结算服务单经订单状态/退款校验后为空");
            return 0;
        }

        // 4.按结算主体聚合（主体 id + 主体类型），周期取服务完结时间所属周期
        String cycle = configReader.getCycle();
        Map<String, List<PendingSettleServeResDTO>> grouped = eligible.stream()
                .collect(Collectors.groupingBy(serve -> subjectKey(serve.getServeProviderId(), serve.getServeProviderType()),
                        LinkedHashMap::new, Collectors.toList()));

        BigDecimal minAmount = configReader.getMinAmount();
        int created = 0;
        List<Long> settledServeIds = new ArrayList<>();

        for (Map.Entry<String, List<PendingSettleServeResDTO>> entry : grouped.entrySet()) {
            List<PendingSettleServeResDTO> group = entry.getValue();
            // 周期按组内最早完结时间归属（半月/周/月）
            LocalDate anchor = group.stream()
                    .map(PendingSettleServeResDTO::getRealServeEndTime)
                    .filter(ObjectUtil::isNotNull)
                    .min(LocalDateTime::compareTo)
                    .map(LocalDateTime::toLocalDate)
                    .orElse(LocalDate.now());
            LocalDate periodStart = periodStart(anchor, cycle);
            LocalDate periodEnd = periodEnd(anchor, cycle);

            PendingSettleServeResDTO first = group.get(0);
            Long subjectId = first.getServeProviderId();
            Integer subjectType = first.getServeProviderType();

            // 5.幂等：已存在同主体同周期结算单则跳过
            if (existsSettlement(subjectId, subjectType, periodStart, periodEnd)) {
                continue;
            }

            // 6.主体级 Redis 锁，防多实例并发重复出单
            String lockKey = LOCK_PREFIX + subjectId + ":" + periodStart.format(PERIOD_FMT) + "-" + periodEnd.format(PERIOD_FMT);
            RLock lock = redissonClient.getFairLock(lockKey);
            boolean locked = false;
            try {
                locked = lock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_MINUTES, TimeUnit.MINUTES);
                if (!locked) {
                    log.warn("结算加锁失败，跳过主体 subjectId={}, period={}~{}", subjectId, periodStart, periodEnd);
                    continue;
                }
                // 双重校验：拿到锁后再查一次，避免等待期间已被其他实例出单
                if (existsSettlement(subjectId, subjectType, periodStart, periodEnd)) {
                    continue;
                }

                // 7.计算明细与汇总（本期仅订单收入项，负项/分摊留 A5）
                List<SettlementItem> items = buildItems(group, orderMap, periodStart, periodEnd);
                if (CollUtil.isEmpty(items)) {
                    continue;
                }
                BigDecimal grossAmount = items.stream().map(SettlementItem::getGross)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal commissionAmount = items.stream().map(SettlementItem::getCommission)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal netAmount = grossAmount.subtract(commissionAmount);

                // 低于最低累积额：本期不出单，累积到下期
                if (netAmount.compareTo(minAmount) < 0) {
                    log.info("主体应结 {} 低于最低结算额 {}，累积下期 subjectId={}", netAmount, minAmount, subjectId);
                    continue;
                }

                // 8.红线复算：汇总必须与明细求和一致，误差 0
                verifyRecompute(grossAmount, commissionAmount, netAmount, items);

                Settlement settlement = buildSettlement(subjectId, subjectType, first.getCityCode(),
                        periodStart, periodEnd, items.size(), grossAmount, commissionAmount, netAmount);
                persister.persist(settlement, items);
                settledServeIds.addAll(items.stream().map(SettlementItem::getServeId).collect(Collectors.toList()));
                created++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("结算加锁被中断 subjectId={}", subjectId, e);
            } catch (Exception e) {
                log.error("主体结算出单失败 subjectId={}, period={}~{}", subjectId, periodStart, periodEnd, e);
            } finally {
                if (locked && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }

        // 9.出单成功后回写服务单结算状态（失败仅告警，不回滚已落库结算单）
        if (CollUtil.isNotEmpty(settledServeIds)) {
            markSettled(settledServeIds);
        }
        log.info("本期结算生成完成，新出结算单 {} 张，涉及服务单 {} 笔", created, settledServeIds.size());
        return created;
    }

    @Override
    public void markSettled(List<Long> serveIds) {
        if (CollUtil.isEmpty(serveIds)) {
            return;
        }
        try {
            ordersServeApi.markSettled(serveIds);
        } catch (Exception e) {
            log.error("回写服务单结算状态失败，serveIds={}，需补偿任务兜底", serveIds, e);
        }
    }

    /**
     * 批量回查订单，按订单 id 建索引。服务单 ordersId 缺失时以服务单 id 兜底（服务单 id 即订单 id）。
     */
    private Map<Long, OrderResDTO> loadOrders(List<PendingSettleServeResDTO> serves) {
        List<Long> orderIds = serves.stream().map(this::resolveOrderId).distinct().collect(Collectors.toList());
        Map<Long, OrderResDTO> result = new HashMap<>();
        for (int i = 0; i < orderIds.size(); i += ORDER_BATCH_SIZE) {
            List<Long> batch = orderIds.subList(i, Math.min(i + ORDER_BATCH_SIZE, orderIds.size()));
            try {
                List<OrderResDTO> orders = ordersApi.queryByIds(batch);
                if (CollUtil.isNotEmpty(orders)) {
                    for (OrderResDTO order : orders) {
                        result.put(order.getId(), order);
                    }
                }
            } catch (Exception e) {
                log.error("批量回查订单失败，batch={}", batch, e);
            }
        }
        return result;
    }

    /**
     * 构建明细：gross 取订单原价小计（缺失回退服务单金额），commission = gross × rate，net = gross − commission。
     */
    private List<SettlementItem> buildItems(List<PendingSettleServeResDTO> group, Map<Long, OrderResDTO> orderMap,
                                            LocalDate periodStart, LocalDate periodEnd) {
        List<SettlementItem> items = new ArrayList<>();
        for (PendingSettleServeResDTO serve : group) {
            Long orderId = resolveOrderId(serve);
            OrderResDTO order = orderMap.get(orderId);

            BigDecimal gross = resolveGross(order, serve);
            if (gross == null || gross.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("结算跳过：gross 非正 serveId={}, orderId={}, gross={}", serve.getId(), orderId, gross);
                continue;
            }

            String cityCode = ObjectUtil.isNotEmpty(order) && ObjectUtil.isNotEmpty(order.getCityCode())
                    ? order.getCityCode() : serve.getCityCode();
            BigDecimal rate = configReader.getRate(serve.getServeProviderType(), cityCode);
            BigDecimal commission = gross.multiply(rate).setScale(MONEY_SCALE, RoundingMode.DOWN);
            BigDecimal net = gross.subtract(commission).setScale(MONEY_SCALE, RoundingMode.DOWN);

            SettlementItem item = SettlementItem.builder()
                    .settlementId(null)
                    .orderId(orderId)
                    .serveId(serve.getId())
                    .itemType(SettlementItemTypeEnum.ORDER_INCOME.getCode())
                    .gross(gross)
                    .commissionRate(rate.setScale(RATE_SCALE, RoundingMode.DOWN))
                    .commission(commission)
                    .net(net)
                    .remark(null)
                    .createTime(LocalDateTime.now())
                    .build();
            items.add(item);
        }
        return items;
    }

    /**
     * gross 原价小计：优先订单 totalAmount；缺失时回退单价×数量；再缺失回退服务单金额。
     */
    private BigDecimal resolveGross(OrderResDTO order, PendingSettleServeResDTO serve) {
        if (order != null) {
            if (order.getTotalAmount() != null && order.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
                return order.getTotalAmount().setScale(MONEY_SCALE, RoundingMode.DOWN);
            }
            if (order.getPrice() != null && order.getPurNum() != null) {
                BigDecimal total = order.getPrice().multiply(new BigDecimal(order.getPurNum()));
                return total.setScale(MONEY_SCALE, RoundingMode.DOWN);
            }
        }
        return serve.getOrdersAmount() == null ? BigDecimal.ZERO : serve.getOrdersAmount().setScale(MONEY_SCALE, RoundingMode.DOWN);
    }

    /**
     * 红线复算：明细 gross/commission/net 求和必须与结算单汇总一致，误差 0；不一致拒绝出单并告警。
     */
    private void verifyRecompute(BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount,
                                 List<SettlementItem> items) {
        BigDecimal sumGross = items.stream().map(SettlementItem::getGross).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sumCommission = items.stream().map(SettlementItem::getCommission).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sumNet = items.stream().map(SettlementItem::getNet).reduce(BigDecimal.ZERO, BigDecimal::add);

        if (sumGross.compareTo(grossAmount) != 0
                || sumCommission.compareTo(commissionAmount) != 0
                || sumNet.compareTo(netAmount) != 0) {
            log.error("结算复算不一致，拒绝出单：汇总 gross={}, commission={}, net={}；明细求和 gross={}, commission={}, net={}",
                    grossAmount, commissionAmount, netAmount, sumGross, sumCommission, sumNet);
            throw new IllegalStateException("结算汇总与明细复算不一致，拒绝出单");
        }
    }

    private Settlement buildSettlement(Long subjectId, Integer subjectType, String cityCode,
                                       LocalDate periodStart, LocalDate periodEnd, int orderCount,
                                       BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount) {
        String city = ObjectUtil.isNotEmpty(cityCode) ? cityCode : "GLOBAL";
        String idSuffix = String.valueOf(subjectId % 1_000_000L);
        String settlementNo = "JS" + subjectType + idSuffix + periodStart.format(PERIOD_FMT) + periodEnd.format(PERIOD_FMT);
        LocalDateTime now = LocalDateTime.now();
        return Settlement.builder()
                .settlementNo(settlementNo)
                .subjectId(subjectId)
                .subjectType(subjectType)
                .cityCode(city)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .orderCount(orderCount)
                .grossAmount(grossAmount)
                .commissionAmount(commissionAmount)
                .refundAmount(BigDecimal.ZERO)
                .penaltyAmount(BigDecimal.ZERO)
                .adjustAmount(BigDecimal.ZERO)
                .netAmount(netAmount)
                .platformSubsidy(BigDecimal.ZERO)
                .couponShare(BigDecimal.ZERO)
                .carryForward(BigDecimal.ZERO)
                .status(SettlementStatusEnum.WAIT_CONFIRM.getCode())
                .createTime(now)
                .updateTime(now)
                .build();
    }

    private boolean existsSettlement(Long subjectId, Integer subjectType, LocalDate periodStart, LocalDate periodEnd) {
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Settlement::getSubjectId, subjectId)
                .eq(Settlement::getSubjectType, subjectType)
                .eq(Settlement::getPeriodStart, periodStart)
                .eq(Settlement::getPeriodEnd, periodEnd);
        return settlementMapper.selectCount(wrapper) > 0;
    }

    private Long resolveOrderId(PendingSettleServeResDTO serve) {
        return serve.getOrdersId() != null ? serve.getOrdersId() : serve.getId();
    }

    private String subjectKey(Long subjectId, Integer subjectType) {
        return subjectType + ":" + subjectId;
    }

    /**
     * 周期开始日期：半月（1–15 上半月，16–月末下半月）/ 周（周一）/ 月（月初）。
     */
    private LocalDate periodStart(LocalDate anchor, String cycle) {
        YearMonth ym = YearMonth.from(anchor);
        switch (cycle) {
            case "WEEK":
                return anchor.with(java.time.DayOfWeek.MONDAY);
            case "MONTH":
                return ym.atDay(1);
            case "HALF_MONTH":
            default:
                return anchor.getDayOfMonth() <= 15 ? ym.atDay(1) : ym.atDay(16);
        }
    }

    /**
     * 周期结束日期。
     */
    private LocalDate periodEnd(LocalDate anchor, String cycle) {
        YearMonth ym = YearMonth.from(anchor);
        switch (cycle) {
            case "WEEK":
                return anchor.with(java.time.DayOfWeek.SUNDAY);
            case "MONTH":
                return ym.atEndOfMonth();
            case "HALF_MONTH":
            default:
                return anchor.getDayOfMonth() <= 15 ? ym.atDay(15) : ym.atEndOfMonth();
        }
    }
}
