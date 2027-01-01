package com.itxinfei.housekeeping.trade.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.trade.enums.RefundStatusEnum;
import com.itxinfei.housekeeping.trade.mapper.RefundRecordMapper;
import com.itxinfei.housekeeping.trade.model.domain.RefundRecord;
import com.itxinfei.housekeeping.trade.model.dto.request.RefundRecordPageReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.RefundRecordResDTO;
import com.itxinfei.housekeeping.trade.service.RefundRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author itxinfei（心飞为你飞）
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

    @Override
    public PageResult<RefundRecordResDTO> pageOperation(RefundRecordPageReqDTO req) {
        RefundStatusEnum status = RefundStatusEnum.of(req.getRefundStatus());
        LambdaQueryWrapper<RefundRecord> wrapper = Wrappers.<RefundRecord>lambdaQuery()
                .eq(req.getTradingOrderNo() != null, RefundRecord::getTradingOrderNo, req.getTradingOrderNo())
                .eq(req.getProductOrderNo() != null, RefundRecord::getProductOrderNo, req.getProductOrderNo())
                .eq(req.getRefundNo() != null, RefundRecord::getRefundNo, req.getRefundNo())
                .eq(status != null, RefundRecord::getRefundStatus, status)
                .ge(StrUtil.isNotBlank(req.getMinTime()), RefundRecord::getCreateTime, req.getMinTime())
                .le(StrUtil.isNotBlank(req.getMaxTime()), RefundRecord::getCreateTime, req.getMaxTime())
                .orderByDesc(RefundRecord::getId);

        Page<RefundRecord> page = PageUtils.parsePageQuery(req, RefundRecord.class);
        Page<RefundRecord> result = this.page(page, wrapper);
        List<RefundRecordResDTO> list = result.getRecords().stream()
                .map(this::toResDTO).collect(Collectors.toList());
        return PageResult.of(list, (int) page.getSize(), result.getPages(), result.getTotal());
    }

    private RefundRecordResDTO toResDTO(RefundRecord record) {
        RefundRecordResDTO dto = new RefundRecordResDTO();
        dto.setId(record.getId());
        dto.setTradingOrderNo(record.getTradingOrderNo());
        dto.setProductAppId(record.getProductAppId());
        dto.setProductOrderNo(record.getProductOrderNo());
        dto.setRefundNo(record.getRefundNo());
        dto.setRefundId(record.getRefundId());
        dto.setTradingChannel(record.getTradingChannel());
        RefundStatusEnum status = record.getRefundStatus();
        if (status != null) {
            dto.setRefundStatus(status.getCode());
            dto.setRefundStatusName(status.getValue());
        }
        dto.setRefundCode(record.getRefundCode());
        dto.setRefundMsg(record.getRefundMsg());
        dto.setMemo(record.getMemo());
        dto.setRefundAmount(record.getRefundAmount());
        dto.setTotal(record.getTotal());
        dto.setCreateTime(record.getCreateTime());
        dto.setUpdateTime(record.getUpdateTime());
        return dto;
    }

    @Override
    public boolean updateRefundStatusByNotify(Long refundNo, RefundStatusEnum refundStatus, String refundId,
                                              String refundMsg) {
        RefundRecord record = this.findByRefundNo(refundNo);
        if (record == null) {
            return false;
        }
        // 幂等：退款成功是终态，重复通知不再改动
        if (RefundStatusEnum.SUCCESS == record.getRefundStatus()) {
            return true;
        }
        record.setRefundStatus(refundStatus);
        if (StrUtil.isNotBlank(refundId)) {
            record.setRefundId(refundId);
        }
        if (StrUtil.isNotBlank(refundMsg)) {
            record.setRefundMsg(refundMsg);
        }
        return super.saveOrUpdate(record);
    }
}
