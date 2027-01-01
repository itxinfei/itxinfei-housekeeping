package com.itxinfei.housekeeping.trade.handler.mock;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.json.JSONUtil;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.trade.annotation.PayChannel;
import com.itxinfei.housekeeping.trade.config.MockPayProperties;
import com.itxinfei.housekeeping.trade.enums.TradingStateEnum;
import com.itxinfei.housekeeping.trade.handler.NativePayHandler;
import com.itxinfei.housekeeping.trade.model.domain.Trading;
import com.itxinfei.housekeeping.trade.util.MockSign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * 模拟支付渠道下单实现。
 * <p>
 * 不调用任何第三方，二维码内容指向本服务的收银台页面：扫码者在页面上点"确认支付"，
 * 页面把带签名的参数 POST 回 {@code /open/notify/mock/{enterpriseId}}，
 * 走与微信/支付宝回调同一段验签、金额校验、幂等落库逻辑。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component("mockNativePayHandler")
@PayChannel(type = PayChannelEnum.MOCK)
public class MockNativePayHandler implements NativePayHandler {

    @Resource
    private MockPayProperties mockPayProperties;

    @Override
    public void createDownLineTrading(Trading tradingEntity) throws CommonException {
        String amount = tradingEntity.getTradingAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        Long timestamp = Instant.now().getEpochSecond();
        String sign = MockSign.sign(tradingEntity.getTradingOrderNo(), amount,
                tradingEntity.getEnterpriseId(), timestamp, mockPayProperties.getSecret());

        String payUrl = StrUtil.format("{}/trade/open/mock-pay/page?tradingOrderNo={}&amount={}&enterpriseId={}&ts={}&sign={}",
                StrUtil.removeSuffix(mockPayProperties.getPayBaseUrl(), "/"),
                tradingEntity.getTradingOrderNo(),
                URLUtil.encodeAll(amount),
                tradingEntity.getEnterpriseId(),
                timestamp,
                URLUtil.encodeAll(sign));

        Map<String, Object> placeOrder = new HashMap<>(4);
        placeOrder.put("channel", PayChannelEnum.MOCK.name());
        placeOrder.put("payUrl", payUrl);
        placeOrder.put("expireSeconds", mockPayProperties.getExpireSeconds());

        tradingEntity.setPlaceOrderCode("MOCK");
        tradingEntity.setPlaceOrderMsg(payUrl);
        tradingEntity.setPlaceOrderJson(JSONUtil.toJsonStr(placeOrder));
        tradingEntity.setTradingState(TradingStateEnum.FKZ);
        log.info("模拟支付交易单创建：tradingOrderNo={}, amount={}, payUrl={}",
                tradingEntity.getTradingOrderNo(), amount, payUrl);
    }
}
