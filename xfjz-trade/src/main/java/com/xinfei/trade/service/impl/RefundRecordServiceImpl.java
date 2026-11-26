package com.xinfei.trade.service.impl;

import cn.hutool.core.util.NumberUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.xinfei.trade.enums.RefundStatusEnum;
import com.xinfei.trade.mapper.RefundRecordMapper;
import com.xinfei.trade.model.domain.RefundRecord;
import com.xinfei.trade.service.RefundRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author itxinfei
 * @Description： 退款记录服务实现类
 */
@Service
public class RefundRecordServiceImpl extends ServiceImpl<RefundRecordMapper, RefundRecord> implements RefundRecordService {

    @Override
    public RefundRecord findByRefundNo(Long refundNo) {
        LambdaQueryWrapper<RefundRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundRecord::getRefundNo, refundNo);
        return super.getOne(queryWrapper);
    }

    @Override
    public List<RefundRecord> findByTradingOrderNo(Long tradingOrderNo) {
        LambdaQueryWrapper<RefundRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundRecord::getTradingOrderNo, tradingOrderNo);
        queryWrapper.orderByDesc(RefundRecord::getCreateTime);
        return super.list(queryWrapper);
    }

    @Override
    public List<RefundRecord> findListByProductOrderNo(String productAppId,Long productOrderNo) {
        LambdaQueryWrapper<RefundRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundRecord::getProductOrderNo, productOrderNo)
                        .eq(RefundRecord::getProductAppId, productAppId);
        queryWrapper.orderByDesc(RefundRecord::getCreateTime);
        return super.list(queryWrapper);
    }

    @Override
    public List<RefundRecord> findListByRefundStatus(RefundStatusEnum refundStatus, Integer count) {
        count = NumberUtil.max(count, 10);
        LambdaQueryWrapper<RefundRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundRecord::getRefundStatus, refundStatus)
                .orderByAsc(RefundRecord::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        return list(queryWrapper).stream().limit(count).toList();
    }

    @Override
    public List<RefundRecord> findListByStatusAndCreateTime(RefundStatusEnum refundStatus, LocalDateTime start, LocalDateTime end, Integer count) {
        count = NumberUtil.max(count, 10);
        LambdaQueryWrapper<RefundRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundRecord::getRefundStatus, refundStatus)
                .ge(RefundRecord::getCreateTime, start)
                .lt(RefundRecord::getCreateTime, end)
                .orderByAsc(RefundRecord::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        return list(queryWrapper).stream().limit(count).toList();
    }
}
