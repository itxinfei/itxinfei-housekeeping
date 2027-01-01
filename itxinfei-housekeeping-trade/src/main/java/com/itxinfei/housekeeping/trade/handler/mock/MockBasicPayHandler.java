package com.itxinfei.housekeeping.trade.handler.mock;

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
 * 模拟支付渠道的基础能力：全部本地处理，不查、不退、不关任何第三方。
 * <p>
 * 退款默认成功；要验证"退款失败重试"链路，把 refund_record 的 refund_status 手工改成 1
 * 让定时任务重新查一次（见 docs/方案设计/08-支付链路模拟环境.md）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("mockBasicPayHandler")
@PayChannel(type = PayChannelEnum.MOCK)
public class MockBasicPayHandler implements BasicPayHandler {

    @Override
    public Boolean queryTrading(Trading trading) throws CommonException {
        // 状态只由模拟回调推进，查询不改状态
        return false;
    }

    @Override
    public Boolean closeTrading(Trading trading) throws CommonException {
        trading.setTradingState(TradingStateEnum.QXDD);
        log.info("模拟支付交易单关闭：tradingOrderNo={}", trading.getTradingOrderNo());
        return true;
    }

    @Override
    public Boolean refundTrading(RefundRecord refundRecord) throws CommonException {
        refundRecord.setRefundId("mock-refund-" + refundRecord.getRefundNo());
        refundRecord.setRefundCode("SUCCESS");
        refundRecord.setRefundMsg("模拟渠道退款成功");
        refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
        log.info("模拟支付退款成功：refundNo={}, amount={}", refundRecord.getRefundNo(), refundRecord.getRefundAmount());
        return true;
    }

    @Override
    public Boolean queryRefundTrading(RefundRecord refundRecord) throws CommonException {
        refundRecord.setRefundStatus(RefundStatusEnum.SUCCESS);
        return true;
    }
}
