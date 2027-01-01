package com.itxinfei.housekeeping.trade.handler.offline;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 线下收款渠道下单实现。
 * <p>
 * 现金、对公转账这类收款不经过第三方，没有"统一下单"这一步：这里只把交易单补齐为付款中，
 * 二维码内容为空，等运营在后台确认到账后再置为已付款（见 NotifyService#confirmOfflinePay）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("offlineNativePayHandler")
@PayChannel(type = PayChannelEnum.OFFLINE)
public class OfflineNativePayHandler implements NativePayHandler {

    /**
     * 线下收款单的占位下单码，前端据此不展示二维码
     */
    public static final String PLACE_ORDER_CODE = "OFFLINE";

    @Override
    public void createDownLineTrading(Trading tradingEntity) throws CommonException {
        Map<String, Object> placeOrder = new HashMap<>(4);
        placeOrder.put("channel", PayChannelEnum.OFFLINE.name());
        placeOrder.put("tradingOrderNo", tradingEntity.getTradingOrderNo());
        placeOrder.put("amount", tradingEntity.getTradingAmount());
        placeOrder.put("msg", "线下收款，等待运营确认到账");

        tradingEntity.setPlaceOrderCode(PLACE_ORDER_CODE);
        tradingEntity.setPlaceOrderMsg(StrUtil.format("OFFLINE:{}", tradingEntity.getTradingOrderNo()));
        tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(placeOrder));
        tradingEntity.setTradingState(TradingStateEnum.FKZ);
        log.info("线下收款交易单创建成功：tradingOrderNo={}, amount={}",
                tradingEntity.getTradingOrderNo(), tradingEntity.getTradingAmount());
    }
}
