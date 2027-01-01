package com.itxinfei.housekeeping.common.constants;

/**
 * 静态变量
 *
 * @author itxinfei（心飞为你飞）
 * @version 1.0
 */
public interface MqConstants {
    /**
     * 默认延时时间为-1
     */
    int DEFAULT_DELAY = -1;

    /**
     * 低延迟时间：5秒
     */
    int LOW_DELAY = 5000;

    /**
     * 标准延迟时间：10秒
     */
    int NORMAL_DELAY = 10000;

    /**
     * 延迟交换机关键字
     */
    String DELAYED_KEYWORD = "delayed";

    /**
     * 表明是延迟队列
     */
    String DELAYED = "true";

    /**
     * 定义消息交换机，约定：1：类型都为topic，2：延迟队列命名由.delayed结尾
     */
    interface Exchanges {

        /**
         * 交易（支付）
         */
        String TRADE = "xinfei.exchange.topic.trade";

        /**
         * 评分
         */
        String EVALUATION_SCORE = "evaluation.score";
    }

    /**
     * 定义消息队列
     */
    interface Queues {

        /**
         * 订单微服务：更新支付状态
         */
        String ORDERS_TRADE_UPDATE_STATUS = "xinfei.queue.orders.trade.update.Status";

        /**
         * 订单微服务：更新退款状态
         */
        String ORDERS_REFUND_UPDATE_STATUS = "xinfei.queue.orders.refund.update.Status";

        /**
         * 结算微服务：已结算退款扣回登记（S4-A5）
         */
        String SETTLEMENT_REFUND_DEDUCT = "xinfei.queue.trade.settlement.refund.deduct";

        /**
         * 订单微服务：更新支付状态
         */
        String SCORE_STATISTICS = "xinfei.queue.customer.score.statistics";
    }

    /**
     * 定义路由key
     */
    interface RoutingKeys {

        /**
         * 更新支付状态
         */
        String TRADE_UPDATE_STATUS = "UPDATE_STATUS";

        /**
         * 更新退款状态
         */
        String REFUND_UPDATE_STATUS = "REFUND_UPDATE_STATUS";

        /**
         * 分数统计
         */
        String SCORE_STATISTICS = "evaluation.score.statistics";
    }
}
