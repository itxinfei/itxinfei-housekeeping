package com.xinfei.orders.manager.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.common.model.PageResult;
import com.xinfei.common.utils.DateUtils;
import com.xinfei.mysql.utils.PageUtils;
import com.xinfei.orders.base.enums.BreachHaviorTypeEnum;
import com.xinfei.orders.base.mapper.BreachRecordMapper;
import com.xinfei.orders.base.model.domain.BreachRecord;
import com.xinfei.orders.manager.model.dto.request.BreachRecordPageQueryReqDTO;
import com.xinfei.orders.manager.model.dto.response.BreachRecordResDTO;
import com.xinfei.orders.manager.service.IBreachRecordService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 违约记录 服务实现类
 * </p>
 *
 * @author itxinfei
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
}
