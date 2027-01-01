package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.housekeeping.api.orders.OrdersApi;
import com.itxinfei.housekeeping.api.orders.OrdersServeApi;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.PendingSettleServeResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.ServeProviderIdResDTO;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.common.utils.AssertUtils;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.trade.config.CommissionConfigReader;
import com.itxinfei.housekeeping.trade.enums.SettlementItemTypeEnum;
import com.itxinfei.housekeeping.trade.enums.SettlementStatusEnum;
import com.itxinfei.housekeeping.trade.mapper.SettlementItemMapper;
import com.itxinfei.housekeeping.trade.mapper.SettlementMapper;
import com.itxinfei.housekeeping.trade.mapper.SettlementRefundHoldMapper;
import com.itxinfei.housekeeping.trade.model.domain.Settlement;
import com.itxinfei.housekeeping.trade.model.domain.SettlementItem;
import com.itxinfei.housekeeping.trade.model.domain.SettlementRefundHold;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementAdjustReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementDisputeReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementPayReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementDetailResDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementItemResDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementResDTO;
import com.itxinfei.housekeeping.trade.service.SettlementService;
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
 * 本期"做账不做钱"：不做自动代付/提现，仅生成待确认结算单；
 * 已接入：订单收入 item_type=1、机构券分摊 item_type=6 + platform_subsidy/coupon_share 汇总（S4-A3 + 06 方案）、
 * 平台补贴 item_type=5（次卡权益折扣 / 免上门费，金额记 subsidy_amount，不进 gross/net；历史单按 discountAmount 兜底，07 方案 §五）；
 * 未接入：罚金 item_type=3、人工调整之外的负项结转自动调度。</p>
 *
 * @author itxinfei（心飞为你飞）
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
    @Resource
    private SettlementRefundHoldMapper refundHoldMapper;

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

        // 3.1批量读取支付时券分摊快照（20 §4.3 红线1：结算只读快照，绝不读当前配置）
        Map<Long, OrderCouponShareResDTO> shareSnapshotMap = loadCouponShareSnapshots(eligible);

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

                // 7.计算明细与汇总（订单收入 item_type=1 + 机构券分摊负项 item_type=6）
                ItemBuildResult built = buildItems(group, orderMap, shareSnapshotMap, subjectType);
                List<SettlementItem> items = built.getItems();
                if (CollUtil.isEmpty(items)) {
                    continue;
                }
                BigDecimal grossAmount = items.stream().map(SettlementItem::getGross)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal commissionAmount = items.stream().map(SettlementItem::getCommission)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                // net = 明细净额求和（含 item_type=6 负项），与红线复算口径一致；分摊不进 gross
                BigDecimal netAmount = items.stream().map(SettlementItem::getNet)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 低于最低累积额：本期不出单，累积到下期
                if (netAmount.compareTo(minAmount) < 0) {
                    log.info("主体应结 {} 低于最低结算额 {}，累积下期 subjectId={}", netAmount, minAmount, subjectId);
                    continue;
                }

                // 8.红线复算：汇总必须与明细求和一致，误差 0
                verifyRecompute(grossAmount, commissionAmount, netAmount, items);

                Settlement settlement = buildSettlement(subjectId, subjectType, first.getCityCode(),
                        periodStart, periodEnd, items.size(), grossAmount, commissionAmount, netAmount,
                        built.getCouponShare(), built.getPlatformSubsidy());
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
     * 构建明细（S4-A3）：订单收入 item_type=1 + 机构券分摊负项 item_type=6。
     *
     * <p>计算（20 §4.3，比例只取支付时快照）：</p>
     * <ul>
     *     <li>commission = gross × rate；net(1) = gross − commission；</li>
     *     <li>couponShare = round(couponPaid × shareRate, DOWN)，仅机构主体（UserType.INSTITUTION）计；</li>
     *     <li>capByCommission=true 时 couponShare = min(couponShare, 本单 commission)；超出归平台；</li>
     *     <li>platformSubsidy += couponPaid − couponShare（个体主体 share=0，全额计入）；</li>
     *     <li>couponShare 单列 item_type=6 负项，不进 gross、不影响服务者佣金基数。</li>
     * </ul>
     */
    private ItemBuildResult buildItems(List<PendingSettleServeResDTO> group, Map<Long, OrderResDTO> orderMap,
                                       Map<Long, OrderCouponShareResDTO> shareSnapshotMap, Integer subjectType) {
        List<SettlementItem> items = new ArrayList<>();
        BigDecimal couponShareSum = BigDecimal.ZERO;
        BigDecimal platformSubsidySum = BigDecimal.ZERO;
        boolean capByCommission = configReader.isCapByCommission();
        boolean institution = UserType.INSTITUTION == subjectType;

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

            // 平台补贴（07 方案 §五）：item_type=5，金额记 subsidy_amount，gross/commission/net 恒为 0，
            // 不参与结算单 gross/net 求和（红线：补贴不影响服务者收入）。
            if (order != null) {
                BigDecimal passDiscount = order.getPassDiscountAmount() == null
                        ? BigDecimal.ZERO : order.getPassDiscountAmount();
                BigDecimal freeVisit = order.getFreeVisitFeeAmount() == null
                        ? BigDecimal.ZERO : order.getFreeVisitFeeAmount();

                // 历史单兜底：新列上线前的老单只有合计 discountAmount，按它记一条折扣补贴，不丢数
                if (passDiscount.compareTo(BigDecimal.ZERO) <= 0 && freeVisit.compareTo(BigDecimal.ZERO) <= 0
                        && order.getPassId() != null && order.getDiscountAmount() != null
                        && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal legacy = order.getDiscountAmount().setScale(MONEY_SCALE, RoundingMode.DOWN);
                    items.add(subsidyItem(orderId, serve.getId(), legacy, "次卡权益折扣（历史单兜底：取 discountAmount）"));
                    platformSubsidySum = platformSubsidySum.add(legacy);
                }

                if (passDiscount.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal discount = passDiscount.setScale(MONEY_SCALE, RoundingMode.DOWN);
                    items.add(subsidyItem(orderId, serve.getId(), discount, "次卡权益折扣"));
                    platformSubsidySum = platformSubsidySum.add(discount);
                }
                if (freeVisit.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal free = freeVisit.setScale(MONEY_SCALE, RoundingMode.DOWN);
                    items.add(subsidyItem(orderId, serve.getId(), free, "免上门费补贴"));
                    platformSubsidySum = platformSubsidySum.add(free);
                }
            }

            // 券分摊：无券/未核销（paid 为空或<=0）直接跳过
            OrderCouponShareResDTO snapshot = shareSnapshotMap.get(orderId);
            BigDecimal paid = snapshot == null ? null : snapshot.getCouponPaid();
            if (paid == null || paid.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            paid = paid.setScale(MONEY_SCALE, RoundingMode.DOWN);

            // 红线5：发行方/比例缺失按"平台券 + 0%"处理并告警；绝不读当前配置
            BigDecimal shareRate = snapshot.getCouponShareRate();
            if (shareRate == null) {
                log.error("结算券分摊比例缺失，按 0 处理（不读当前配置） orderId={}", orderId);
                shareRate = BigDecimal.ZERO;
            }

            BigDecimal share = BigDecimal.ZERO;
            if (institution) {
                share = paid.multiply(shareRate).setScale(MONEY_SCALE, RoundingMode.DOWN);
                if (capByCommission && share.compareTo(commission) > 0) {
                    log.info("券分摊超过本单佣金，按佣金封顶 orderId={}, share={}, commission={}", orderId, share, commission);
                    share = commission;
                }
                if (share.compareTo(BigDecimal.ZERO) > 0) {
                    items.add(SettlementItem.builder()
                            .settlementId(null)
                            .orderId(orderId)
                            .serveId(serve.getId())
                            .itemType(SettlementItemTypeEnum.COUPON_SHARE.getCode())
                            .gross(BigDecimal.ZERO)
                            .commissionRate(BigDecimal.ZERO)
                            .commission(BigDecimal.ZERO)
                            .net(share.negate().setScale(MONEY_SCALE, RoundingMode.DOWN))
                            .remark("券分摊：发行方=" + (snapshot.getCouponIssuer() == null ? 1 : snapshot.getCouponIssuer())
                                    + "，比例=" + shareRate + "，实抵=" + paid)
                            .createTime(LocalDateTime.now())
                            .build());
                    couponShareSum = couponShareSum.add(share);
                }
            }
            platformSubsidySum = platformSubsidySum.add(paid.subtract(share));
        }

        ItemBuildResult result = new ItemBuildResult();
        result.setItems(items);
        result.setCouponShare(couponShareSum);
        result.setPlatformSubsidy(platformSubsidySum);
        return result;
    }

    /**
     * 构造一条平台补贴明细（item_type=5）：金额放 subsidy_amount，gross/commission/net 恒为 0。
     */
    private SettlementItem subsidyItem(Long orderId, Long serveId, BigDecimal amount, String remark) {
        return SettlementItem.builder()
                .settlementId(null)
                .orderId(orderId)
                .serveId(serveId)
                .itemType(SettlementItemTypeEnum.PLATFORM_SUBSIDY.getCode())
                .gross(BigDecimal.ZERO)
                .commissionRate(BigDecimal.ZERO)
                .commission(BigDecimal.ZERO)
                .net(BigDecimal.ZERO)
                .subsidyAmount(amount)
                .remark(remark)
                .createTime(LocalDateTime.now())
                .build();
    }

    /**
     * 批量读取订单支付段券分摊快照（Feign orders-manager inner）。
     * 失败时返回空 Map 并告警——漏算优于错算，且不会中断出单。
     */
    private Map<Long, OrderCouponShareResDTO> loadCouponShareSnapshots(List<PendingSettleServeResDTO> serves) {
        Map<Long, OrderCouponShareResDTO> result = new HashMap<>();
        List<Long> orderIds = serves.stream().map(this::resolveOrderId).distinct().collect(Collectors.toList());
        for (int i = 0; i < orderIds.size(); i += ORDER_BATCH_SIZE) {
            List<Long> batch = orderIds.subList(i, Math.min(i + ORDER_BATCH_SIZE, orderIds.size()));
            try {
                List<OrderCouponShareResDTO> snapshots = ordersApi.queryCouponShareByIds(batch);
                if (CollUtil.isNotEmpty(snapshots)) {
                    for (OrderCouponShareResDTO snapshot : snapshots) {
                        if (snapshot != null && snapshot.getOrderId() != null) {
                            result.put(snapshot.getOrderId(), snapshot);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("批量读取券分摊快照失败，该批次按无券处理 batch={}", batch, e);
            }
        }
        return result;
    }

    /**
     * 明细构建结果：明细列表 + 两个附加汇总额。
     */
    private static final class ItemBuildResult {
        private List<SettlementItem> items;
        private BigDecimal couponShare;
        private BigDecimal platformSubsidy;

        public List<SettlementItem> getItems() {
            return items;
        }

        public void setItems(List<SettlementItem> items) {
            this.items = items;
        }

        public BigDecimal getCouponShare() {
            return couponShare;
        }

        public void setCouponShare(BigDecimal couponShare) {
            this.couponShare = couponShare;
        }

        public BigDecimal getPlatformSubsidy() {
            return platformSubsidy;
        }

        public void setPlatformSubsidy(BigDecimal platformSubsidy) {
            this.platformSubsidy = platformSubsidy;
        }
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
                                       BigDecimal grossAmount, BigDecimal commissionAmount, BigDecimal netAmount,
                                       BigDecimal couponShare, BigDecimal platformSubsidy) {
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
                .platformSubsidy(platformSubsidy.setScale(MONEY_SCALE, RoundingMode.DOWN))
                .couponShare(couponShare.setScale(MONEY_SCALE, RoundingMode.DOWN))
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

    // ============================== S4-A4 确认 / 异议 / 打款 / 调整 / 归档 ==============================

    @Override
    public PageResult<SettlementResDTO> pageSubjectSettlements(PageQueryDTO query, Long subjectId, Integer subjectType) {
        AssertUtils.isNotNull(subjectId, "登录主体缺失");
        AssertUtils.isNotNull(subjectType, "登录主体类型缺失");
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Settlement::getSubjectId, subjectId)
                .eq(Settlement::getSubjectType, subjectType)
                .orderByDesc(Settlement::getId);
        Page<Settlement> page = PageUtils.parsePageQuery(query, Settlement.class);
        Page<Settlement> result = settlementMapper.selectPage(page, wrapper);
        return PageUtils.toPage(result, SettlementResDTO.class);
    }

    @Override
    public PageResult<SettlementResDTO> pageOperationSettlements(PageQueryDTO query, Integer status, Integer subjectType) {
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Settlement::getStatus, status)
                .eq(subjectType != null, Settlement::getSubjectType, subjectType)
                .orderByDesc(Settlement::getId);
        Page<Settlement> page = PageUtils.parsePageQuery(query, Settlement.class);
        Page<Settlement> result = settlementMapper.selectPage(page, wrapper);
        return PageUtils.toPage(result, SettlementResDTO.class);
    }

    @Override
    public SettlementDetailResDTO detail(Long id, Long subjectId, Integer subjectType) {
        Settlement settlement = getRequired(id);
        assertOwned(settlement, subjectId, subjectType);
        LambdaQueryWrapper<SettlementItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SettlementItem::getSettlementId, id)
                .orderByAsc(SettlementItem::getId);
        List<SettlementItem> items = settlementItemMapper.selectList(wrapper);
        SettlementDetailResDTO detail = new SettlementDetailResDTO();
        detail.setSettlement(BeanUtils.copyBean(settlement, SettlementResDTO.class));
        detail.setItems(BeanUtils.copyToList(items, SettlementItemResDTO.class));
        return detail;
    }

    @Override
    public void confirm(Long id, Long subjectId, Integer subjectType, String operator) {
        Settlement settlement = getRequired(id);
        assertOwned(settlement, subjectId, subjectType);
        AssertUtils.in(settlement.getStatus(), "当前状态不可确认",
                SettlementStatusEnum.WAIT_CONFIRM.getCode(), SettlementStatusEnum.DISPUTED.getCode());
        LocalDateTime now = LocalDateTime.now();
        settlement.setStatus(SettlementStatusEnum.CONFIRMED.getCode());
        settlement.setConfirmAt(now);
        settlement.setConfirmBy(operator);
        settlement.setUpdateTime(now);
        persister.update(settlement);
    }

    @Override
    public void dispute(Long id, Long subjectId, Integer subjectType, SettlementDisputeReqDTO req) {
        AssertUtils.isNotNull(req, "异议请求不能为空");
        AssertUtils.isNotBlank(req.getReason(), "异议原因必填");
        AssertUtils.isNotEmpty(req.getItemIds(), "至少选择一条争议明细");
        Settlement settlement = getRequired(id);
        assertOwned(settlement, subjectId, subjectType);
        AssertUtils.in(settlement.getStatus(), "当前状态不可提异议",
                SettlementStatusEnum.WAIT_CONFIRM.getCode());
        // 校验争议明细归属本结算单
        List<SettlementItem> items = listItems(id);
        List<Long> ownedIds = items.stream().map(SettlementItem::getId).collect(Collectors.toList());
        for (Long itemId : req.getItemIds()) {
            AssertUtils.isTrue(ownedIds.contains(itemId), "争议明细不属于本结算单：" + itemId);
        }
        LocalDateTime now = LocalDateTime.now();
        settlement.setStatus(SettlementStatusEnum.DISPUTED.getCode());
        settlement.setDisputeReason(req.getReason());
        settlement.setUpdateTime(now);
        persister.update(settlement);
    }

    @Override
    public void registerPay(Long id, SettlementPayReqDTO req) {
        AssertUtils.isNotNull(req, "打款请求不能为空");
        AssertUtils.isNotBlank(req.getPayVoucher(), "付款凭证号必填");
        AssertUtils.isNotNull(req.getPayAt(), "打款时间必填");
        AssertUtils.isNotBlank(req.getPayOperator(), "打款操作人必填");
        AssertUtils.isNotNull(req.getPayAmount(), "打款金额必填");

        Settlement settlement = getRequired(id);
        AssertUtils.isTrue(SettlementStatusEnum.CONFIRMED.getCode().equals(settlement.getStatus()),
                "仅已确认结算单可打款");

        // 凭证号去重：一张凭证不可核销多单
        Long voucherCount = settlementMapper.selectCount(new LambdaQueryWrapper<Settlement>()
                .eq(Settlement::getPayVoucher, req.getPayVoucher())
                .ne(Settlement::getId, id));
        AssertUtils.isTrue(voucherCount == null || voucherCount == 0, "付款凭证号已被使用：" + req.getPayVoucher());

        // 打款金额必须等于应结净额，差 1 分拒绝
        AssertUtils.equals(req.getPayAmount().setScale(MONEY_SCALE, RoundingMode.DOWN),
                settlement.getNetAmount().setScale(MONEY_SCALE, RoundingMode.DOWN),
                "打款金额与应结净额不一致，拒绝打款");

        LocalDateTime now = LocalDateTime.now();
        settlement.setStatus(SettlementStatusEnum.PAID.getCode());
        settlement.setPayAt(req.getPayAt());
        settlement.setPayVoucher(req.getPayVoucher());
        settlement.setPayOperator(req.getPayOperator());
        settlement.setUpdateTime(now);
        persister.update(settlement);
    }

    @Override
    public void adjust(Long id, SettlementAdjustReqDTO req) {
        AssertUtils.isNotNull(req, "调整请求不能为空");
        AssertUtils.isNotBlank(req.getReason(), "调整原因必填");
        AssertUtils.isNotNull(req.getAdjustAmount(), "调整金额必填");
        Settlement settlement = getRequired(id);
        // 已确认及之后金额不可改，只能走异议流程
        AssertUtils.in(settlement.getStatus(), "当前状态不可人工调整",
                SettlementStatusEnum.WAIT_CONFIRM.getCode(), SettlementStatusEnum.DISPUTED.getCode());

        BigDecimal adjustAmount = req.getAdjustAmount().setScale(MONEY_SCALE, RoundingMode.DOWN);
        LocalDateTime now = LocalDateTime.now();

        SettlementItem adjustItem = SettlementItem.builder()
                .settlementId(id)
                .orderId(null)
                .serveId(null)
                .itemType(SettlementItemTypeEnum.ADJUST.getCode())
                .gross(BigDecimal.ZERO)
                .commissionRate(BigDecimal.ZERO)
                .commission(BigDecimal.ZERO)
                .net(adjustAmount)
                .remark(req.getReason())
                .createTime(now)
                .build();

        BigDecimal oldAdjust = settlement.getAdjustAmount() == null ? BigDecimal.ZERO : settlement.getAdjustAmount();
        BigDecimal oldNet = settlement.getNetAmount() == null ? BigDecimal.ZERO : settlement.getNetAmount();
        settlement.setAdjustAmount(oldAdjust.add(adjustAmount).setScale(MONEY_SCALE, RoundingMode.DOWN));
        settlement.setNetAmount(oldNet.add(adjustAmount).setScale(MONEY_SCALE, RoundingMode.DOWN));
        settlement.setUpdateTime(now);
        persister.updateWithItem(settlement, adjustItem);
    }

    @Override
    public void archive(Long id) {
        Settlement settlement = getRequired(id);
        AssertUtils.isTrue(SettlementStatusEnum.PAID.getCode().equals(settlement.getStatus()),
                "仅已打款结算单可归档");
        LocalDateTime now = LocalDateTime.now();
        settlement.setStatus(SettlementStatusEnum.ARCHIVED.getCode());
        settlement.setUpdateTime(now);
        persister.update(settlement);
    }

    @Override
    public void resolveDispute(Long id, String reply, boolean accepted) {
        AssertUtils.isNotBlank(reply, "处理结论必填");
        Settlement settlement = getRequired(id);
        AssertUtils.isTrue(SettlementStatusEnum.DISPUTED.getCode().equals(settlement.getStatus()),
                "仅有异议结算单可处理");
        LocalDateTime now = LocalDateTime.now();
        if (accepted) {
            // 认错：经人工调整后回到待确认，等待主体重新确认
            settlement.setStatus(SettlementStatusEnum.WAIT_CONFIRM.getCode());
            settlement.setDisputeReason(reply);
        } else {
            // 不认：保留有异议状态，写入回复
            settlement.setDisputeReason(reply);
        }
        settlement.setUpdateTime(now);
        persister.update(settlement);
    }

    @Override
    public Settlement getRequired(Long id) {
        AssertUtils.isNotNull(id, "结算单 id 必填");
        Settlement settlement = settlementMapper.selectById(id);
        if (settlement == null) {
            throw new BadRequestException("结算单不存在：" + id);
        }
        return settlement;
    }

    /**
     * 查结算单全部明细。
     */
    private List<SettlementItem> listItems(Long settlementId) {
        LambdaQueryWrapper<SettlementItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SettlementItem::getSettlementId, settlementId);
        return settlementItemMapper.selectList(wrapper);
    }

    /**
     * 主体归属校验：subjectId/subjectType 为空（运营视角）跳过；否则必须与结算单主体一致，防越权。
     */
    private void assertOwned(Settlement settlement, Long subjectId, Integer subjectType) {
        if (subjectId == null || subjectType == null) {
            return;
        }
        AssertUtils.equals(subjectId, settlement.getSubjectId(), "无权查看他人结算单");
        AssertUtils.equals(subjectType, settlement.getSubjectType(), "无权查看他人结算单");
    }

    // ============================== S4-A5 已结算退款负项 ==============================

    /**
     * 待扣回登记状态：待扣回
     */
    private static final int HOLD_STATUS_PENDING = 0;
    /**
     * 待扣回登记状态：已入下期结算单
     */
    private static final int HOLD_STATUS_DONE = 1;

    @Override
    public void registerSettledRefund(Long orderId, Long refundNo) {
        if (orderId == null) {
            return;
        }
        // 幂等：同订单已登记（待扣回/已扣回）则跳过，防退款回调重复入队
        Long exist = refundHoldMapper.selectCount(new LambdaQueryWrapper<SettlementRefundHold>()
                .eq(SettlementRefundHold::getOrderId, orderId));
        if (exist != null && exist > 0) {
            log.info("退款扣回已登记，跳过 orderId={}", orderId);
            return;
        }

        // 定位原结算单：订单必须已进入历史结算单（状态 3/4/5）才扣回；未出单的退款由出单环节排除
        SettlementItem sourceItem = findSettledIncomeItem(orderId);
        if (sourceItem == null) {
            log.info("订单未进入结算单，退款不登记扣回 orderId={}", orderId);
            return;
        }
        Settlement source = settlementMapper.selectById(sourceItem.getSettlementId());
        if (source == null) {
            log.warn("扣回登记：原结算单缺失 itemId={}, orderId={}", sourceItem.getId(), orderId);
            return;
        }

        // 扣回额 = 该单已结算 net（服务者实得部分），不是用户退款额；下限 0，不出现负扣回
        BigDecimal deduct = sourceItem.getNet() == null ? BigDecimal.ZERO : sourceItem.getNet();
        deduct = deduct.max(BigDecimal.ZERO).setScale(MONEY_SCALE, RoundingMode.DOWN);
        if (deduct.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("原结算净额为 0，无需扣回 orderId={}", orderId);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        SettlementRefundHold hold = SettlementRefundHold.builder()
                .orderId(orderId)
                .serveId(sourceItem.getServeId())
                .subjectId(source.getSubjectId())
                .subjectType(source.getSubjectType())
                .cityCode(source.getCityCode())
                .deductAmount(deduct)
                .sourceSettlementId(source.getId())
                .status(HOLD_STATUS_PENDING)
                .refundNo(refundNo)
                .remark("已结算后退款，下期扣回")
                .createTime(now)
                .updateTime(now)
                .build();
        refundHoldMapper.insert(hold);
        log.info("登记退款扣回 orderId={}, 主体={}/{}, 扣回额={}", orderId, source.getSubjectType(), source.getSubjectId(), deduct);
    }

    @Override
    public void applyPendingRefundDeductions() {
        List<SettlementRefundHold> pending = refundHoldMapper.selectList(
                new LambdaQueryWrapper<SettlementRefundHold>()
                        .eq(SettlementRefundHold::getStatus, HOLD_STATUS_PENDING)
                        .orderByAsc(SettlementRefundHold::getCreateTime));
        if (CollUtil.isEmpty(pending)) {
            return;
        }

        // 按主体聚合到下期结算单
        Map<String, List<SettlementRefundHold>> grouped = pending.stream()
                .collect(Collectors.groupingBy(hold -> hold.getSubjectType() + ":" + hold.getSubjectId(),
                        LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<String, List<SettlementRefundHold>> entry : grouped.entrySet()) {
            List<SettlementRefundHold> group = entry.getValue();
            SettlementRefundHold first = group.get(0);
            Long subjectId = first.getSubjectId();
            Integer subjectType = first.getSubjectType();
            String cityCode = first.getCityCode();

            LocalDate anchor = LocalDate.now();
            String cycle = configReader.getCycle();
            LocalDate periodStart = periodStart(anchor, cycle);
            LocalDate periodEnd = periodEnd(anchor, cycle);

            // 幂等：同主体同周期已有结算单则把负项追加到该单；否则新建一张仅含负项的待确认单
            Settlement settlement = findExisting(subjectId, subjectType, periodStart, periodEnd);
            List<SettlementItem> items = new ArrayList<>();
            for (SettlementRefundHold hold : group) {
                SettlementItem item = SettlementItem.builder()
                        .settlementId(null)
                        .orderId(hold.getOrderId())
                        .serveId(hold.getServeId())
                        .itemType(SettlementItemTypeEnum.REFUND_DEDUCT.getCode())
                        .gross(BigDecimal.ZERO)
                        .commissionRate(BigDecimal.ZERO)
                        .commission(BigDecimal.ZERO)
                        .net(hold.getDeductAmount().negate().setScale(MONEY_SCALE, RoundingMode.DOWN))
                        .remark("退款扣回，原结算单 #" + hold.getSourceSettlementId())
                        .createTime(LocalDateTime.now())
                        .build();
                item.setRefundSourceOrderId(hold.getOrderId());
                items.add(item);
            }

            if (settlement == null) {
                BigDecimal gross = BigDecimal.ZERO;
                BigDecimal commission = BigDecimal.ZERO;
                BigDecimal net = items.stream().map(SettlementItem::getNet).reduce(BigDecimal.ZERO, BigDecimal::add);
                settlement = buildSettlement(subjectId, subjectType, cityCode, periodStart, periodEnd,
                        items.size(), gross, commission, net,
                        BigDecimal.ZERO, BigDecimal.ZERO);
                settlement.setRefundAmount(items.stream().map(SettlementItem::getNet).map(BigDecimal::abs)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                persister.persist(settlement, items);
            } else {
                appendDeductionItems(settlement, items);
            }

            // 标记登记已入账
            for (SettlementRefundHold hold : group) {
                hold.setStatus(HOLD_STATUS_DONE);
                hold.setUpdateTime(LocalDateTime.now());
                refundHoldMapper.updateById(hold);
            }
            log.info("退款扣回已入下期结算单 subject={}/{}, 扣回明细 {} 条", subjectType, subjectId, items.size());
        }
    }

    /**
     * 查订单在历史结算单中的收入明细（item_type=1）。
     */
    private SettlementItem findSettledIncomeItem(Long orderId) {
        LambdaQueryWrapper<SettlementItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SettlementItem::getOrderId, orderId)
                .eq(SettlementItem::getItemType, SettlementItemTypeEnum.ORDER_INCOME.getCode())
                .orderByDesc(SettlementItem::getCreateTime);
        // 不用 last(" limit 1")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；同订单收入明细理论上唯一，多条时取首张
        List<SettlementItem> items = settlementItemMapper.selectList(wrapper);
        return items.isEmpty() ? null : items.get(0);
    }

    /**
     * 追加负项明细到已有结算单，回写退款扣回合计与净额。
     */
    private void appendDeductionItems(Settlement settlement, List<SettlementItem> items) {
        BigDecimal extraRefund = items.stream().map(SettlementItem::getNet).map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal extraNet = items.stream().map(SettlementItem::getNet).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal oldRefund = settlement.getRefundAmount() == null ? BigDecimal.ZERO : settlement.getRefundAmount();
        BigDecimal oldNet = settlement.getNetAmount() == null ? BigDecimal.ZERO : settlement.getNetAmount();
        settlement.setRefundAmount(oldRefund.add(extraRefund).setScale(MONEY_SCALE, RoundingMode.DOWN));
        settlement.setNetAmount(oldNet.add(extraNet).setScale(MONEY_SCALE, RoundingMode.DOWN));
        settlement.setUpdateTime(LocalDateTime.now());
        persister.updateWithItems(settlement, items);
    }

    /**
     * 查同主体同周期已有结算单。
     */
    private Settlement findExisting(Long subjectId, Integer subjectType, LocalDate periodStart, LocalDate periodEnd) {
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Settlement::getSubjectId, subjectId)
                .eq(Settlement::getSubjectType, subjectType)
                .eq(Settlement::getPeriodStart, periodStart)
                .eq(Settlement::getPeriodEnd, periodEnd);
        // 不用 last(" limit 1")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）
        List<Settlement> list = settlementMapper.selectList(wrapper);
        return list.isEmpty() ? null : list.get(0);
    }
}
