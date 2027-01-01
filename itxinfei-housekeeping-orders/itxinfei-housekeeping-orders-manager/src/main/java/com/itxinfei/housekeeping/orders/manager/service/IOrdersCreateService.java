package com.itxinfei.housekeeping.orders.manager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersPayReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.PlaceOrderReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersPayResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.PlaceOrderResDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 下单服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-10
 */
public interface IOrdersCreateService extends IService<Orders> {

    /**
     * 获取可用优惠券
     *
     * @param serveId 服务id
     * @param purNum  购买数量
     * @return 可用优惠券列表
     */
    List<AvailableCouponsResDTO> getAvailableCoupons(Long serveId, Integer purNum);

    /**
     * 下单
     *
     * @param placeOrderReqDTO
     * @return
     */
    PlaceOrderResDTO placeOrder(PlaceOrderReqDTO placeOrderReqDTO);

    /**
     * 更新支付状态
     *
     * @param id        订单id
     * @param payStatus 支付状态
     */
    Boolean updatePayStatus(Long id, Integer payStatus);

    /**
     * 更新退款状态
     *
     * @param id           订单id
     * @param refundStatus 退款状态
     * @param refundId     第三方支付的退款单号
     * @param refundNo     支付服务退款单号
     */
    Boolean updateRefundStatus(Long id, Integer refundStatus, String refundId, Long refundNo);



    /**
     * 生成订单id（{yyMMdd}{13位序号}），重做等旁路下单复用同一序列
     *
     * @return 订单id
     */
    Long nextOrdersId();

    /**
     * 线下收款确认（现金/对公转账）：运营确认到账后，把线下交易单置为已付款并推进订单。
     * <p>
     * 走交易域同一路段库逻辑（金额校验、幂等、MQ 通知），不是订单侧直接改状态。
     *
     * @param id           订单id
     * @param actualAmount 实收金额，必须与订单实付金额一致
     * @param memo         备注（现金/对公转账等）
     * @param operator     操作人标识
     * @return 是否成功
     */
    Boolean confirmOfflinePay(Long id, BigDecimal actualAmount, String memo, String operator);

    /**
     * 生成订单
     *
     * @param orders
     */
    void add(Orders orders);

    /**
     * 生成订单 使用优惠券
     *
     * @param orders   订单信息
     * @param couponId 优惠券id
     */
    void addWithCoupon(Orders orders, Long couponId);

    /**
     * 使用次卡下单：核销一次并计算折扣，走全局事务（MK-CARD-001）
     *
     * @param orders 订单
     * @param passId 次卡id
     */
    void addWithPass(Orders orders, Long passId);

    /**
     * 支付成功， 其他信息暂且不填
     *
     * @param tradeStatusMsg 交易状态消息
     */
    void paySuccess(TradeStatusMsg tradeStatusMsg);

    /**
     * 支付取消/失败：待支付订单按取消处理（GAP-PAY-005 回调取消分支）
     *
     * @param tradeStatusMsg 交易状态消息
     */
    void payCancel(TradeStatusMsg tradeStatusMsg);

    /**
     * 订单支付
     *
     * @param id              订单id
     * @param ordersPayReqDTO 订单支付请求体
     * @return 订单支付响应体
     */
    OrdersPayResDTO pay(Long id, OrdersPayReqDTO ordersPayReqDTO);



    /**
     * 支付结果查询失败（trade 服务不可用或调用异常）的返回值。
     * 与「未支付」区分开：查不到不代表没付，不能据此自动取消订单。
     */
    int PAY_QUERY_FAILED = -1;

    /**
     * 请求支付服务查询支付结果
     *
     * @param id 订单id
     * @return 支付状态；trade 不可用时返回 {@link #PAY_QUERY_FAILED}
     */
    int getPayResultFromTradServer(Long id);

    /**
     * 查询超时订单id列表
     *
     * @param count 数量
     * @return 订单id列表
     */
    List<Orders> queryOverTimePayOrdersListByCount(Integer count);


}
