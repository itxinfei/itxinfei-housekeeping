package com.xinfei.api.trade.enums;

/**
 * 支付渠道枚举
 *
 * @author zzj
 * @version 1.0
 */
public enum PayChannelEnum {

    ALI_PAY("支付宝"),
    WECHAT_PAY("微信支付"),
    /**
     * 线下收款：现金、对公转账、上门当面收款。
     * 不调用任何第三方接口，仍生成交易单，由运营确认收款后置为已付款。
     */
    OFFLINE("线下收款");

    private final String value;

    PayChannelEnum(String value) {
        this.value = value;
    }


    public String getValue() {
        return this.value;
    }

}
