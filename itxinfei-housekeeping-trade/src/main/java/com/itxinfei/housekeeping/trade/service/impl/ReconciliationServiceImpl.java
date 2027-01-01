package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.rabbitmq.client.RabbitClient;
import com.itxinfei.housekeeping.trade.enums.ReconcileDiffTypeEnum;
import com.itxinfei.housekeeping.trade.enums.ReconcileHandleStatusEnum;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.mapper.ReconciliationDiffMapper;
import com.itxinfei.housekeeping.trade.model.domain.ReconciliationDiff;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.model.dto.RefundRecordDTO;
import com.itxinfei.housekeeping.trade.model.dto.TradingDTO;
import com.itxinfei.housekeeping.trade.service.BasicPayService;
import com.itxinfei.housekeeping.trade.service.ReconciliationService;
import com.itxinfei.housekeeping.trade.service.RefundRecordService;
import com.itxinfei.housekeeping.trade.service.TradingService;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 日终对账服务实现（GAP-PAY-003）
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class ReconciliationServiceImpl implements ReconciliationService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Resource
    private TradingService tradingService;
    @Resource
    private RefundRecordService refundRecordService;
    @Resource
    private BasicPayService basicPayService;
    @Resource
    private ReconciliationDiffMapper reconciliationDiffMapper;
    @Resource
    private RabbitClient rabbitClient;

    /**
     * 单日扫描上限，避免单日数据量过大
     */
    @Value("${xinfei.job.reconcile.count:500}")
    private Integer reconcileCount;

    @Override
    public int reconcile(LocalDate reconcileDate) {
        LocalDate date = reconcileDate == null ? LocalDate.now().minusDays(1) : reconcileDate;
        LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(date.plusDays(1), LocalTime.MIN);
        String dateStr = date.format(DATE_FMT);

        List<ReconciliationDiff> diffs = new ArrayList<>();
        diffs.addAll(reconcileTrading(dateStr, start, end));
        diffs.addAll(reconcileRefund(dateStr, start, end));

        // 同业务同日已有 OPEN 差异则不重复落库，覆盖更新说明
        for (ReconciliationDiff diff : diffs) {
            upsertDiff(diff);
        }

        int size = diffs.size();
        XxlJobHelper.log("日终对账完成 date={} 差异 {} 条", dateStr, size);
        log.info("日终对账完成 date={} 差异 {} 条", dateStr, size);
        return size;
    }

    /**
     * 复核付款单：扫描对账日仍处于中间态（付款中/付款失败）的记录，逐单向渠道复核。
     */
    private List<ReconciliationDiff> reconcileTrading(String dateStr, LocalDateTime start, LocalDateTime end) {
        List<ReconciliationDiff> diffs = new ArrayList<>();
        List<Trading> stuckList = new ArrayList<>();
        stuckList.addAll(tradingService.findListByStateAndCreateTime(TradingStateEnum.FKZ, start, end, reconcileCount));
        stuckList.addAll(tradingService.findListByStateAndCreateTime(TradingStateEnum.FKSB, start, end, reconcileCount));

        List<TradeStatusMsg> tradeMsgList = new ArrayList<>();
        for (Trading trading : stuckList) {
            try {
                TradingDTO channel = basicPayService.queryTradingResult(trading.getTradingOrderNo());
                if (channel == null || channel.getTradingState() == null) {
                    diffs.add(buildDiff(dateStr, "TRADE", trading, ReconcileDiffTypeEnum.STUCK,
                            trading.getTradingState().name(), null, trading.getTradingAmount(), null,
                            trading.getTransactionId(), "渠道查询无结果或渠道不可用，需人工核查"));
                    continue;
                }
                TradingStateEnum channelState = channel.getTradingState();
                boolean stateChanged = channelState != trading.getTradingState();
                boolean amountMismatch = channel.getTradingAmount() != null
                        && trading.getTradingAmount() != null
                        && channel.getTradingAmount().compareTo(trading.getTradingAmount()) != 0;

                if (stateChanged) {
                    // 渠道已终态而本地仍中间态：basicPayService 已回写本地记录，补发状态消息补偿订单侧
                    tradeMsgList.add(TradeStatusMsg.builder()
                            .tradingOrderNo(trading.getTradingOrderNo())
                            .productOrderNo(trading.getProductOrderNo())
                            .productAppId(trading.getProductAppId())
                            .transactionId(channel.getTransactionId())
                            .tradingChannel(trading.getTradingChannel())
                            .statusCode(channelState.getCode())
                            .statusName(channelState.name())
                            .info("日终对账补偿：本地[" + trading.getTradingState().name() + "]→渠道[" + channelState.name() + "]")
                            .build());
                }
                if (amountMismatch) {
                    diffs.add(buildDiff(dateStr, "TRADE", trading, ReconcileDiffTypeEnum.AMOUNT_MISMATCH,
                            trading.getTradingState().name(), channelState.name(),
                            trading.getTradingAmount(), channel.getTradingAmount(),
                            channel.getTransactionId(), "金额不符，需人工核查"));
                } else if (stateChanged) {
                    diffs.add(buildDiff(dateStr, "TRADE", trading, ReconcileDiffTypeEnum.STATE_MISMATCH,
                            trading.getTradingState().name(), channelState.name(),
                            trading.getTradingAmount(), channel.getTradingAmount(),
                            channel.getTransactionId(), "状态不符，已按渠道结果回写并补偿通知"));
                }
            } catch (Exception e) {
                XxlJobHelper.log("付款单对账出错 trading={}", trading.getTradingOrderNo(), e);
                diffs.add(buildDiff(dateStr, "TRADE", trading, ReconcileDiffTypeEnum.STUCK,
                        trading.getTradingState().name(), null, trading.getTradingAmount(), null,
                        trading.getTransactionId(), "渠道复核异常：" + e.getMessage()));
            }
        }

        if (CollUtil.isNotEmpty(tradeMsgList)) {
            rabbitClient.sendMsg(MqConstants.Exchanges.TRADE, MqConstants.RoutingKeys.TRADE_UPDATE_STATUS,
                    JSONUtil.toJsonStr(tradeMsgList));
        }
        return diffs;
    }

    /**
     * 复核退款单：扫描对账日仍处于退款中/发起退款的记录，逐单向渠道复核。
     */
    private List<ReconciliationDiff> reconcileRefund(String dateStr, LocalDateTime start, LocalDateTime end) {
        List<ReconciliationDiff> diffs = new ArrayList<>();
        List<RefundRecord> stuckList = new ArrayList<>();
        stuckList.addAll(refundRecordService.findListByStatusAndCreateTime(RefundStatusEnum.SENDING, start, end, reconcileCount));
        stuckList.addAll(refundRecordService.findListByStatusAndCreateTime(RefundStatusEnum.APPLY_REFUND, start, end, reconcileCount));

        List<TradeStatusMsg> refundMsgList = new ArrayList<>();
        for (RefundRecord refund : stuckList) {
            try {
                RefundRecordDTO channel = basicPayService.queryRefundTrading(refund.getRefundNo());
                if (channel == null || channel.getRefundStatus() == null) {
                    diffs.add(buildDiff(dateStr, "REFUND", refund, ReconcileDiffTypeEnum.STUCK,
                            refund.getRefundStatus().name(), null, refund.getRefundAmount(), null,
                            refund.getRefundId(), "渠道查询无结果或渠道不可用，需人工核查"));
                    continue;
                }
                RefundStatusEnum channelState = channel.getRefundStatus();
                boolean stateChanged = channelState != refund.getRefundStatus();
                boolean amountMismatch = channel.getTotal() != null && refund.getRefundAmount() != null
                        && channel.getTotal().compareTo(refund.getRefundAmount()) < 0;

                if (stateChanged) {
                    refundMsgList.add(TradeStatusMsg.builder()
                            .tradingOrderNo(refund.getTradingOrderNo())
                            .productOrderNo(refund.getProductOrderNo())
                            .productAppId(refund.getProductAppId())
                            .refundNo(refund.getRefundNo())
                            .statusCode(channelState.getCode())
                            .statusName(channelState.name())
                            .info("日终对账补偿：本地[" + refund.getRefundStatus().name() + "]→渠道[" + channelState.name() + "]")
                            .build());
                }
                if (channelState == RefundStatusEnum.FAIL) {
                    diffs.add(buildDiff(dateStr, "REFUND", refund, ReconcileDiffTypeEnum.STATE_MISMATCH,
                            refund.getRefundStatus().name(), channelState.name(),
                            refund.getRefundAmount(), null, refund.getRefundId(),
                            "渠道退款失败，需人工重新发起退款"));
                } else if (stateChanged) {
                    diffs.add(buildDiff(dateStr, "REFUND", refund, ReconcileDiffTypeEnum.STATE_MISMATCH,
                            refund.getRefundStatus().name(), channelState.name(),
                            refund.getRefundAmount(), null, refund.getRefundId(),
                            "状态不符，已按渠道结果回写并补偿通知"));
                } else if (amountMismatch) {
                    diffs.add(buildDiff(dateStr, "REFUND", refund, ReconcileDiffTypeEnum.AMOUNT_MISMATCH,
                            refund.getRefundStatus().name(), channelState.name(),
                            refund.getRefundAmount(), null, refund.getRefundId(), "退款金额超过原单金额，需人工核查"));
                }
            } catch (Exception e) {
                XxlJobHelper.log("退款单对账出错 refundNo={}", refund.getRefundNo(), e);
                diffs.add(buildDiff(dateStr, "REFUND", refund, ReconcileDiffTypeEnum.STUCK,
                        refund.getRefundStatus().name(), null, refund.getRefundAmount(), null,
                        refund.getRefundId(), "渠道复核异常：" + e.getMessage()));
            }
        }

        if (CollUtil.isNotEmpty(refundMsgList)) {
            rabbitClient.sendMsg(MqConstants.Exchanges.TRADE, MqConstants.RoutingKeys.REFUND_UPDATE_STATUS,
                    JSONUtil.toJsonStr(refundMsgList));
        }
        return diffs;
    }

    private ReconciliationDiff buildDiff(String dateStr, String bizType, Trading trading, ReconcileDiffTypeEnum diffType,
                                         String localState, String channelState, BigDecimal localAmount,
                                         BigDecimal channelAmount, String thirdOrderId, String remark) {
        return ReconciliationDiff.builder()
                .reconcileDate(dateStr)
                .bizType(bizType)
                .tradingOrderNo(trading.getTradingOrderNo())
                .productOrderNo(trading.getProductOrderNo())
                .productAppId(trading.getProductAppId())
                .tradingChannel(trading.getTradingChannel())
                .diffType(diffType.getCode())
                .localState(localState)
                .channelState(channelState)
                .localAmount(localAmount)
                .channelAmount(channelAmount)
                .thirdOrderId(thirdOrderId)
                .handleStatus(ReconcileHandleStatusEnum.OPEN.getCode())
                .remark(remark)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
    }

    private ReconciliationDiff buildDiff(String dateStr, String bizType, RefundRecord refund, ReconcileDiffTypeEnum diffType,
                                         String localState, String channelState, BigDecimal localAmount,
                                         BigDecimal channelAmount, String thirdOrderId, String remark) {
        return ReconciliationDiff.builder()
                .reconcileDate(dateStr)
                .bizType(bizType)
                .tradingOrderNo(refund.getTradingOrderNo())
                .refundNo(refund.getRefundNo())
                .productOrderNo(refund.getProductOrderNo())
                .productAppId(refund.getProductAppId())
                .tradingChannel(refund.getTradingChannel())
                .diffType(diffType.getCode())
                .localState(localState)
                .channelState(channelState)
                .localAmount(localAmount)
                .channelAmount(channelAmount)
                .thirdOrderId(thirdOrderId)
                .handleStatus(ReconcileHandleStatusEnum.OPEN.getCode())
                .remark(remark)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
    }

    /**
     * 同业务同日已有 OPEN 差异时更新说明，否则新增。
     */
    private void upsertDiff(ReconciliationDiff diff) {
        LambdaQueryWrapper<ReconciliationDiff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReconciliationDiff::getReconcileDate, diff.getReconcileDate())
                .eq(ReconciliationDiff::getBizType, diff.getBizType())
                .eq(diff.getRefundNo() == null, ReconciliationDiff::getTradingOrderNo, diff.getTradingOrderNo())
                .eq(diff.getRefundNo() != null, ReconciliationDiff::getRefundNo, diff.getRefundNo())
                .eq(ReconciliationDiff::getHandleStatus, ReconcileHandleStatusEnum.OPEN.getCode());
        // 不用 last("LIMIT 1")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）
        List<ReconciliationDiff> existList = reconciliationDiffMapper.selectList(wrapper);
        ReconciliationDiff exist = existList.isEmpty() ? null : existList.get(0);
        if (exist != null) {
            exist.setDiffType(diff.getDiffType());
            exist.setChannelState(diff.getChannelState());
            exist.setChannelAmount(diff.getChannelAmount());
            exist.setRemark(diff.getRemark());
            exist.setUpdateTime(LocalDateTime.now());
            reconciliationDiffMapper.updateById(exist);
        } else {
            reconciliationDiffMapper.insert(diff);
        }
    }

    @Override
    public List<ReconciliationDiff> listDiff(String handleStatus, Integer limit) {
        LambdaQueryWrapper<ReconciliationDiff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(handleStatus != null, ReconciliationDiff::getHandleStatus, handleStatus)
                .orderByDesc(ReconciliationDiff::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        int maxRows = limit == null || limit <= 0 ? 100 : limit;
        return reconciliationDiffMapper.selectList(wrapper).stream().limit(maxRows).toList();
    }

    @Override
    public void handleDiff(Long id, String handleStatus, String remark) {
        ReconciliationDiff diff = reconciliationDiffMapper.selectById(id);
        if (diff == null) {
            throw new com.itxinfei.housekeeping.common.expcetions.BadRequestException("对账差异记录不存在");
        }
        if (!ReconcileHandleStatusEnum.RESOLVED.getCode().equals(handleStatus)
                && !ReconcileHandleStatusEnum.IGNORED.getCode().equals(handleStatus)) {
            throw new com.itxinfei.housekeeping.common.expcetions.BadRequestException("处理状态仅支持 RESOLVED/IGNORED");
        }
        diff.setHandleStatus(handleStatus);
        diff.setRemark(remark);
        diff.setUpdateTime(LocalDateTime.now());
        reconciliationDiffMapper.updateById(diff);
    }
}
