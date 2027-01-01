package com.itxinfei.housekeeping.orders.manager.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.DateUtils;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.orders.base.enums.BreachHaviorTypeEnum;
import com.itxinfei.housekeeping.orders.base.mapper.BreachRecordMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.BreachRecord;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.BreachAggregateReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.BreachRecordPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.BreachAggregateResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.BreachRecordResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IBreachRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 违约记录 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-08-02
 */
@Service
public class BreachRecordServiceImpl extends ServiceImpl<BreachRecordMapper, BreachRecord> implements IBreachRecordService {


    @Override
    public void add(BreachRecord breachRecord) {
        breachRecord.setBreachDay(DateUtils.getDay());
        breachRecord.setBreachTime(DateUtils.now());
        baseMapper.insert(breachRecord);
    }


    @Override
    public int count(Long serveProviderId, BreachHaviorTypeEnum breachHaviorTypeEnum, int breachDay) {
        return lambdaQuery().eq(BreachRecord::getServeProviderId, serveProviderId)
                .eq(BreachRecord::getBehaviorType, breachHaviorTypeEnum.getType())
                .eq(BreachRecord::getBreachDay, breachDay)
                .count().intValue();
    }

    @Override
    public PageResult<BreachRecordResDTO> pageQuery(BreachRecordPageQueryReqDTO req) {
        Page<BreachRecord> page = PageUtils.parsePageQuery(req, BreachRecord.class);
        LambdaQueryWrapper<BreachRecord> wrapper = Wrappers.<BreachRecord>lambdaQuery()
                .eq(req.getServeProviderId() != null, BreachRecord::getServeProviderId, req.getServeProviderId())
                .eq(req.getServeProviderType() != null, BreachRecord::getServeProviderType, req.getServeProviderType())
                .eq(req.getBehaviorType() != null, BreachRecord::getBehaviorType, req.getBehaviorType())
                .eq(req.getOrdersId() != null, BreachRecord::getOrdersId, req.getOrdersId())
                .ge(req.getMinBreachTime() != null && !req.getMinBreachTime().isEmpty(),
                        BreachRecord::getBreachTime, req.getMinBreachTime())
                .le(req.getMaxBreachTime() != null && !req.getMaxBreachTime().isEmpty(),
                        BreachRecord::getBreachTime, req.getMaxBreachTime())
                .orderByDesc(BreachRecord::getBreachTime);
        Page<BreachRecord> result = page(page, wrapper);
        return PageUtils.toPage(result, BreachRecordResDTO.class);
    }

    @Override
    public List<BreachAggregateResDTO> aggregate(BreachAggregateReqDTO req) {
        LambdaQueryWrapper<BreachRecord> wrapper = Wrappers.<BreachRecord>lambdaQuery()
                .eq(req.getServeProviderId() != null, BreachRecord::getServeProviderId, req.getServeProviderId())
                .eq(req.getServeProviderType() != null, BreachRecord::getServeProviderType, req.getServeProviderType())
                .select(BreachRecord::getServeProviderId, BreachRecord::getServeProviderType, BreachRecord::getBreachTime);
        List<BreachRecord> records = list(wrapper);

        LocalDateTime threshold = LocalDateTime.now().minusDays(30);
        Map<Long, BreachAggregateResDTO> map = new LinkedHashMap<>();
        for (BreachRecord record : records) {
            Long providerId = record.getServeProviderId();
            if (providerId == null) {
                continue;
            }
            BreachAggregateResDTO dto = map.computeIfAbsent(providerId, k -> {
                BreachAggregateResDTO d = new BreachAggregateResDTO();
                d.setServeProviderId(providerId);
                d.setServeProviderType(record.getServeProviderType());
                d.setTotalCount(0);
                d.setRecent30Count(0);
                return d;
            });
            dto.setTotalCount(dto.getTotalCount() + 1);
            if (record.getBreachTime() != null && !record.getBreachTime().isBefore(threshold)) {
                dto.setRecent30Count(dto.getRecent30Count() + 1);
            }
        }

        List<BreachAggregateResDTO> list = new ArrayList<>(map.values());
        list.sort((a, b) -> {
            int compare = Integer.compare(b.getRecent30Count(), a.getRecent30Count());
            if (compare != 0) {
                return compare;
            }
            return Integer.compare(b.getTotalCount(), a.getTotalCount());
        });
        return list;
    }
}
