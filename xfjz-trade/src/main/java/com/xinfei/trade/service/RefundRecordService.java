package com.xinfei.trade.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.xinfei.common.model.PageResult;
import com.xinfei.trade.enums.RefundStatusEnum;
import com.xinfei.trade.model.domain.RefundRecord;
import com.xinfei.trade.model.dto.request.RefundRecordPageReqDTO;
import com.xinfei.trade.model.dto.response.RefundRecordResDTO;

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
}
