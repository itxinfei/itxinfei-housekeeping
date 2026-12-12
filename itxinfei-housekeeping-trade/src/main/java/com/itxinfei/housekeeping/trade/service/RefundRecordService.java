package com.itxinfei.housekeeping.trade.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.dto.request.RefundRecordPageReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.RefundRecordResDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description： 退款记录表服务类
 */
public interface RefundRecordService extends IService<RefundRecord> {

    /**
     * 根据退款单号查询退款记录
     *
     * @param refundNo 退款单号
     * @return 退款记录数据
     */
    RefundRecord findByRefundNo(Long refundNo);

    /**
     * 根据交易单号查询退款单
     *
     * @param tradingOrderNo 交易单号
     * @return 退款列表
     */
    List<RefundRecord> findByTradingOrderNo(Long tradingOrderNo);

    /**
     * 根据订单号查询退款列表
     *
     * @param productAppId 业务系统标识
     * @param productOrderNo 订单号
     * @return 退款列表
     */
    List<RefundRecord> findListByProductOrderNo(String productAppId,Long productOrderNo);

    /***
     * 按状态查询退款单，按照时间正序排序
     *
     * @param refundStatus 状态
     * @param count 查询数量，默认查询10条
     * @return 退款单数据列表
     */
    List<RefundRecord> findListByRefundStatus(RefundStatusEnum refundStatus, Integer count);

    /**
     * 按退款状态与创建时间区间扫描退款单（日终对账用，GAP-PAY-003）
     *
     * @param refundStatus 退款状态
     * @param start 起始创建时间（含）
     * @param end 截止创建时间（不含）
     * @param count 上限
     * @return 退款单列表
     */
    List<RefundRecord> findListByStatusAndCreateTime(RefundStatusEnum refundStatus, LocalDateTime start, LocalDateTime end, Integer count);

    /**
     * 运营端退款记录分页查询（OP-REF-001）。
     *
     * @param req 查询入参
     * @return 退款记录分页
     */
    PageResult<RefundRecordResDTO> pageOperation(RefundRecordPageReqDTO req);

    /**
     * 三方退款异步回调落库：按退款单号幂等更新退款状态。
     * <p>
     * 已是终态（SUCCESS）的记录直接返回 true，避免三方重复通知把状态打回 SENDING；
     * 退款单不存在返回 false，由调用方决定是否响应失败让三方重试。
     *
     * @param refundNo     退款单号（out_refund_no）
     * @param refundStatus 目标状态
     * @param refundId     三方退款单号（微信 refund_id / 支付宝 refund_fee 流水）
     * @param refundMsg    原始报文或摘要，落库备查
     * @return 是否处理成功（记录不存在或状态冲突时 false）
     */
    boolean updateRefundStatusByNotify(Long refundNo, RefundStatusEnum refundStatus, String refundId, String refundMsg);
}
