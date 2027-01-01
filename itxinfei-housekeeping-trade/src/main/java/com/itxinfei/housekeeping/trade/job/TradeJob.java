package com.itxinfei.housekeeping.trade.job;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.common.constants.MqConstants;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.rabbitmq.client.RabbitClient;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.handler.HandlerFactory;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.model.dto.RefundRecordDTO;
import com.itxinfei.housekeeping.trade.model.dto.TradingDTO;
import com.itxinfei.housekeeping.trade.service.BasicPayService;
import com.itxinfei.housekeeping.trade.service.IOrderInsuranceService;
import com.itxinfei.housekeeping.trade.service.PayNotifyTaskService;
import com.itxinfei.housekeeping.trade.service.ReconciliationService;
import com.itxinfei.housekeeping.trade.service.RefundRecordService;
import com.itxinfei.housekeeping.trade.service.SettlementService;
import com.itxinfei.housekeeping.trade.service.TradingService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 交易任务，主要是查询订单的支付状态 和 退款的成功状态
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
@Slf4j
@Component
public class TradeJob {

    @Value("${xinfei.job.trading.count:100}")
    private Integer tradingCount;
    @Value("${xinfei.job.refund.count:100}")
    private Integer refundCount;
    @Resource
    private TradingService tradingService;
    @Resource
    private RefundRecordService refundRecordService;
    @Resource
    private BasicPayService basicPayService;
    @Resource
    private RabbitClient rabbitClient;
    @Resource
    private ReconciliationService reconciliationService;
    @Resource
    private SettlementService settlementService;
    @Resource
    private IOrderInsuranceService orderInsuranceService;
    @Resource
    private PayNotifyTaskService payNotifyTaskService;

    /**
     * 分片广播方式查询支付状态
     * 逻辑：每次最多查询{tradingCount}个未完成的交易单，交易单id与shardTotal取模，值等于shardIndex进行处理
     */
    @XxlJob("tradingJob")
    public void tradingJob() {
        // 分片参数
        int shardIndex = NumberUtil.max(XxlJobHelper.getShardIndex(), 0);
        int shardTotal = NumberUtil.max(XxlJobHelper.getShardTotal(), 1);

        List<Trading> list = this.tradingService.findListByTradingState(TradingStateEnum.FKZ, tradingCount);
        if (CollUtil.isEmpty(list)) {
            XxlJobHelper.log("查询到交易单列表为空！shardIndex = {}, shardTotal = {}", shardIndex, shardTotal);
            return;
        }

        //定义消息通知列表，只要是状态不为【付款中】就需要通知其他系统
        List<TradeStatusMsg> tradeMsgList = new ArrayList<>();
        for (Trading trading : list) {
            if (trading.getTradingOrderNo() % shardTotal != shardIndex) {
                continue;
            }
            try {
                //查询交易单
                TradingDTO tradingDTO = this.basicPayService.queryTradingResult(trading.getTradingOrderNo());
                if (TradingStateEnum.FKZ != tradingDTO.getTradingState()) {
                    TradeStatusMsg tradeStatusMsg = TradeStatusMsg.builder()
                            .tradingOrderNo(trading.getTradingOrderNo())
                            .productOrderNo(trading.getProductOrderNo())
                            .productAppId(trading.getProductAppId())
                            .transactionId(tradingDTO.getTransactionId())
                            .tradingChannel(tradingDTO.getTradingChannel())
                            .statusCode(tradingDTO.getTradingState().getCode())
                            .statusName(tradingDTO.getTradingState().name())
                            .info(tradingDTO.getMemo())//备注信息
                            .build();
                    tradeMsgList.add(tradeStatusMsg);
                }else{
                    //如果是未支付，需要判断下时间，超过20分钟未支付的订单需要关闭订单以及设置状态为QXDD
                   long between = LocalDateTimeUtil.between(trading.getCreateTime(), LocalDateTimeUtil.now(), ChronoUnit.MINUTES);
                    if (between >= 20) {
                        try {
                            basicPayService.closeTrading(trading.getTradingOrderNo());
                        } catch (Exception e) {
                            log.error("超过20分钟未支付自动关单出现异常,交易单号:{}",trading.getTradingOrderNo());
                        }
                    }
                }
            } catch (Exception e) {
                XxlJobHelper.log("查询交易单出错！shardIndex = {}, shardTotal = {}, trading = {}", shardIndex, shardTotal, trading, e);
            }
        }

        if (CollUtil.isEmpty(tradeMsgList)) {
            return;
        }

        //发送消息通知其他系统
        String msg = JSONUtil.toJsonStr(tradeMsgList);
        rabbitClient.sendMsg(MqConstants.Exchanges.TRADE, MqConstants.RoutingKeys.TRADE_UPDATE_STATUS, msg);
    }

    /**
     * 分片广播方式查询退款状态（GAP-PAY-003：退款重试/状态同步任务）
     * 扫描退款中的记录，主动向支付渠道查询最新退款结果并回写；终态（成功/失败）通知订单侧。
     */
    @XxlJob("refundJob")
    public void refundJob() {
        // 分片参数
        int shardIndex = NumberUtil.max(XxlJobHelper.getShardIndex(), 0);
        int shardTotal = NumberUtil.max(XxlJobHelper.getShardTotal(), 1);

        List<RefundRecord> list = this.refundRecordService.findListByRefundStatus(RefundStatusEnum.SENDING, refundCount);
        if (CollUtil.isEmpty(list)) {
            XxlJobHelper.log("查询到退款单列表为空！shardIndex = {}, shardTotal = {}", shardIndex, shardTotal);
            return;
        }

        // 定义消息通知列表，只要是状态不为【退款中】就需要通知其他系统
        List<TradeStatusMsg> tradeMsgList = new ArrayList<>();

        for (RefundRecord refundRecord : list) {
            if (refundRecord.getRefundNo() % shardTotal != shardIndex) {
                continue;
            }
            try {
                // 查询退款单最新状态并回写
                RefundRecordDTO refundRecordDTO = this.basicPayService.queryRefundTrading(refundRecord.getRefundNo());
                if (RefundStatusEnum.SENDING != refundRecordDTO.getRefundStatus()) {
                    TradeStatusMsg tradeStatusMsg = TradeStatusMsg.builder()
                            .tradingOrderNo(refundRecord.getTradingOrderNo())
                            .productOrderNo(refundRecord.getProductOrderNo())
                            .productAppId(refundRecord.getProductAppId())
                            .refundNo(refundRecord.getRefundNo())
                            .statusCode(refundRecordDTO.getRefundStatus().getCode())
                            .statusName(refundRecordDTO.getRefundStatus().name())
                            .info(refundRecordDTO.getRefundMsg())
                            .build();
                    tradeMsgList.add(tradeStatusMsg);
                }
            } catch (Exception e) {
                XxlJobHelper.log("查询退款单出错！shardIndex = {}, shardTotal = {}, refundRecord = {}", shardIndex, shardTotal, refundRecord, e);
            }
        }

        if (CollUtil.isEmpty(tradeMsgList)) {
            return;
        }

        // 发送消息通知其他系统
        String msg = JSONUtil.toJsonStr(tradeMsgList);
        rabbitClient.sendMsg(MqConstants.Exchanges.TRADE, MqConstants.RoutingKeys.REFUND_UPDATE_STATUS, msg);
    }

    /**
     * 日终对账（GAP-PAY-003）：T+1 复核对账日的付款单/退款单，僵死单向渠道复核回写并补偿通知，差异落对账差异表。
     * 调度建议：每日凌晨执行，分片单节点即可。
     */
    @XxlJob("reconcileJob")
    public void reconcileJob() {
        int diffCount = this.reconciliationService.reconcile(null);
        XxlJobHelper.log("日终对账完成，差异 {} 条", diffCount);
    }

    /**
     * 结算生成（S4-A3，GAP-SET-001）：扫描已完成且过售后期的服务单，按主体聚合生成待确认结算单。
     * 做账不做钱：本期不出自动代付；调度建议按结算周期（默认半月）执行。
     */
    @XxlJob("settlementJob")
    public void settlementJob() {
        int count = this.settlementService.generateSettlements();
        XxlJobHelper.log("结算生成完成，新出结算单 {} 张", count);
        // S4-A5：把已结算后退款登记的待扣回项聚合成下期负项明细
        this.settlementService.applyPendingRefundDeductions();
    }

    /**
     * 保障出单重试（TR-INS-001）：扫待出单/失败的保障记录重试出单，调度建议 5 分钟一次。
     */
    @XxlJob("insuranceJob")
    public void insuranceJob() {
        int count = this.orderInsuranceService.retryPending(200);
        XxlJobHelper.log("保障出单重试完成，处理 {} 条", count);
    }

    /**
     * 业务回调投递（pay_notify_task）：扫到期任务投 HTTP 回调，失败按 1/2/4/8/16 分钟退避，6 次后转人工。
     * 调度建议 1 分钟一次；只影响外部项目（itxinfei-eldercare/itxinfei-social 等），itxinfei-housekeeping 内部走 MQ 不受影响。
     */
    @XxlJob("payNotifyJob")
    public void payNotifyJob() {
        int count = this.payNotifyTaskService.dispatchPending();
        XxlJobHelper.log("业务回调投递完成，本轮成功 {} 条", count);
    }
}
