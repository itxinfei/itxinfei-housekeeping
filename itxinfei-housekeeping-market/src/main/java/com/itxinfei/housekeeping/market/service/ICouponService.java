package com.itxinfei.housekeeping.market.service;

import com.itxinfei.housekeeping.api.market.dto.request.CompensationCouponReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CompensationCouponResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponShareSnapshotDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponUseResDTO;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.model.domain.Coupon;
import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.market.model.dto.request.CouponOperationPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.CouponVoidReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.SeizeCouponReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponVoidResultResDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-16
 */
public interface ICouponService extends IService<Coupon> {

    /**
     * 运营端查询同一个活动的优惠券
     * @param couponOperationPageQueryReqDTO
     * @return
     */
    PageResult<CouponInfoResDTO> queryForPageOfOperation(CouponOperationPageQueryReqDTO couponOperationPageQueryReqDTO);

    /**
     * 滚动查询用户优惠券列表
     *
     * @param lastId 上一批查询最后一条优惠券的id
     * @param userId 查询用户的id
     * @param status 优惠券状态
     * @return 优惠券列表
     */
    List<CouponInfoResDTO> queryForList(Long lastId, Long userId, Integer status);



    /**
     * 作废指定活动未使用的优惠券
     * @param activityId
     */
    void revoke(Long activityId);

    /**
     * 统计获取优惠券领取数量
     *
     * @param activityId
     * @return
     */
    Integer countReceiveNumByActivityId(Long activityId);

    /**
     * 过期优惠券处理
     */
    void processExpireCoupon();

    /**
     * 查询当前用户可使用的优惠券（未使用、在有效期内、满足门槛、活动适用范围匹配）
     *
     * @param totalAmount 订单总金额
     * @param cityCode    下单城市编码，可空
     * @param serveItemId 下单服务项id，可空
     * @return 可用券列表
     */
    List<AvailableCouponsResDTO> getAvailable(BigDecimal totalAmount, String cityCode, Long serveItemId);

    /**
     * 核销优惠券：校验归属/状态/门槛后置为已使用并写核销记录
     *
     * @param reqDTO 核销请求（券id、订单id、总金额）
     * @return 优惠金额
     */
    CouponUseResDTO use(CouponUseReqDTO reqDTO);

    /**
     * 优惠券使用回退：订单取消/退款时把已核销券退回为未使用，写回退记录
     *
     * @param reqDTO 回退请求（券id、订单id、用户id）
     */
    void useBack(CouponUseBackReqDTO reqDTO);

    /**
     * 按订单号回退该单已核销的优惠券（订单取消/退款时调用）
     *
     * @param ordersId 订单号
     */
    void useBackByOrdersId(Long ordersId);

    /**
     * 统计用户未使用优惠券数量（账号注销前置校验，CU-AUTH-002）
     *
     * @param userId 用户id
     * @return 未使用券数量
     */
    Integer countUnusedByUserId(Long userId);

    /**
     * 用户领取活动券：Lua 预扣库存 + 写同步队列，异步落库（GAP-MK-002）
     *
     * @param activityId 活动id
     * @param cityCode  当前用户城市编码，可空；传入时校验活动城市范围
     */
    void seizeCoupon(Long activityId, String cityCode);

    /**
     * 抢券结果异步落库：为用户生成未使用优惠券（由同步队列处理器调用）
     *
     * @param activityId 活动id
     * @param userId     用户id
     */
    void saveSeizedCoupon(Long activityId, Long userId);

    /**
     * 承诺补偿定向赠券：为指定用户落一张无门槛直减补偿券（PRM-001，内部接口）
     *
     * @param reqDTO 受赠用户、面额、活动id、有效期天数、来源订单
     * @return 落库券信息（券id、面额、有效期）
     */
    CompensationCouponResDTO grantCompensationCoupon(CompensationCouponReqDTO reqDTO);

    /**
     * 按订单号查已核销券分摊信息（支付成功时固化快照用，内部接口）
     *
     * @param ordersId 订单号
     * @return 券分摊快照；未查到返回 null
     */
    CouponShareSnapshotDTO getShareSnapshotByOrdersId(Long ordersId);

    /**
     * 按券id查券分摊信息（对账/补算用，内部接口）
     *
     * @param id 优惠券id
     * @return 券分摊快照；未查到返回 null
     */
    CouponShareSnapshotDTO getShareSnapshotById(Long id);

    /**
     * 运营端手动作废优惠券（OP-CPN-003）：仅未使用券可作废，记作废原因与操作人，返回失败明细。
     *
     * @param req 作废入参（券id列表、原因）
     * @return 作废结果（成功数、失败明细）
     */
    CouponVoidResultResDTO voidCoupons(CouponVoidReqDTO req);
}
