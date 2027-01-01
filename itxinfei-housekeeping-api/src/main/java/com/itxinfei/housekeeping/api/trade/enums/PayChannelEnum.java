package com.itxinfei.housekeeping.api.trade.enums;

/**
 * 支付渠道枚举
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
public enum PayChannelEnum {

    ALI_PAY("支付宝"),
    WECHAT_PAY("微信支付"),
    /**
     * 线下收款：现金、对公转账、上门当面收款。
     * 不调用任何第三方接口，仍生成交易单，由运营确认收款后置为已付款。
     */
    OFFLINE("线下收款"),
    /**
     * 模拟支付：自建收银台，不调用任何第三方。
     * 用于微信无沙箱时的全链路回归（下单、回调验签、金额校验、幂等、退款），以及离线/CI 环境。
     */
    MOCK("模拟支付"),
    /**
     * Antom（蚂蚁国际）跨境收单，CKP Hosted 托管收银台。
     * 沙箱 clientId 形如 SANDBOX_xxxx，存在 pay_channel.app_id；企业标识仍用内部数字。
     */
    ANTOM("Antom跨境收单");

    private final String value;

    PayChannelEnum(String value) {
        this.value = value;
    }


    public String getValue() {
        return this.value;
    }

}
