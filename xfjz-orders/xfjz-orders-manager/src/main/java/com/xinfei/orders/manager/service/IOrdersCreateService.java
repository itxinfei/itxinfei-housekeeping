package com.xinfei.orders.manager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.IService;
import com.xinfei.api.market.dto.request.CouponUseBackReqDTO;
import com.xinfei.api.market.dto.response.AvailableCouponsResDTO;
import com.xinfei.api.orders.dto.response.OrderResDTO;
import com.xinfei.api.orders.dto.response.OrderSimpleResDTO;
import com.xinfei.common.model.PageResult;
import com.xinfei.common.model.msg.TradeStatusMsg;
import com.xinfei.orders.base.model.domain.Orders;
import com.xinfei.orders.manager.model.dto.OrderCancelDTO;
import com.xinfei.orders.manager.model.dto.request.OrderPageQueryReqDTO;
import com.xinfei.orders.manager.model.dto.request.OrdersPayReqDTO;
import com.xinfei.orders.manager.model.dto.request.PlaceOrderReqDTO;
import com.xinfei.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.xinfei.orders.manager.model.dto.response.OrdersPayResDTO;
import com.xinfei.orders.manager.model.dto.response.PlaceOrderResDTO;

import java.util.List;

/**
 * <p>
 * 下单服务类
 * </p>
 *
 * @author itxinfei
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
     * 请求支付服务查询支付结果
     *
     * @param id 订单id
     * @return 订单支付响应体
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
