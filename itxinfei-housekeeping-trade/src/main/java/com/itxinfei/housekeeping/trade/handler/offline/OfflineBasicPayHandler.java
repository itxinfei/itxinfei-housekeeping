package com.itxinfei.housekeeping.trade.handler.offline;

import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.BasicPayHandler;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 线下收款渠道的基础支付能力。
 * <p>
 * 现金/对公转账没有第三方可查、可关、可退，这里全部本地处理：
 * 查询不改状态（状态只由运营确认收款推进）；关单直接置取消；
 * 退款按"运营已实际退回并登记"处理，置退款成功，退款单号带 offline- 前缀便于对账甄别。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("offlineBasicPayHandler")
@PayChannel(type = PayChannelEnum.OFFLINE)
public class OfflineBasicPayHandler implements BasicPayHandler {

    @Override
    public Boolean queryTrading(Trading trading) throws CommonException {
        // 线下渠道没有第三方可查，状态只由运营确认收款（confirmOfflinePay）或超时关单推进
        return false;
    }

    @Override
    public Boolean closeTrading(Trading trading) throws CommonException {
        trading.setTradingState(TradingStateEnum.QXDD);
        log.info("线下收款交易单关闭：tradingOrderNo={}", trading.getTradingOrderNo());
        return true;
    }

    @Override
    public Boolean refundTrading(RefundRecord refundRecord) throws CommonException {
        // 线下退款由运营当面/转账退回后在本系统登记，渠道侧无接口可调
        refundRecord.setRefundId("offline-refund-" + refundRecord.getRefundNo());
        refundRecord.setRefundCode("SUCCESS");
        refundRecord.setRefundMsg("线下退款已由运营完成并登记");
        refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
        log.info("线下收款退款登记成功：refundNo={}, amount={}",
                refundRecord.getRefundNo(), refundRecord.getRefundAmount());
        return true;
    }

    @Override
    public Boolean queryRefundTrading(RefundRecord refundRecord) throws CommonException {
        // 已登记即为终态，查询不改变结果
        refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
        return true;
    }
}
