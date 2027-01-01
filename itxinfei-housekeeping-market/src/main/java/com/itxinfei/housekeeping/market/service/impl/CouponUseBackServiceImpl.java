package com.itxinfei.housekeeping.market.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.mapper.CouponMapper;
import com.itxinfei.housekeeping.market.mapper.CouponUseBackMapper;
import com.itxinfei.housekeeping.market.model.domain.Coupon;
import com.itxinfei.housekeeping.market.model.domain.CouponUseBack;
import com.itxinfei.housekeeping.market.model.dto.request.CouponUseBackPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponUseBackResDTO;
import com.itxinfei.housekeeping.market.service.ICouponUseBackService;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 优惠券使用回退记录 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-18
 */
@Service
public class CouponUseBackServiceImpl extends ServiceImpl<CouponUseBackMapper, CouponUseBack> implements ICouponUseBackService {

    @Resource
    private CouponMapper couponMapper;

    @Override
    public PageResult<CouponUseBackResDTO> pageQuery(CouponUseBackPageQueryReqDTO req) {
        Page<CouponUseBack> page = PageUtils.parsePageQuery(req, CouponUseBack.class);
        LambdaQueryWrapper<CouponUseBack> wrapper = Wrappers.<CouponUseBack>lambdaQuery()
                .eq(req.getCouponId() != null, CouponUseBack::getCouponId, req.getCouponId())
                .eq(req.getUserId() != null, CouponUseBack::getUserId, req.getUserId())
                .ge(req.getMinUseBackTime() != null && !req.getMinUseBackTime().isEmpty(),
                        CouponUseBack::getUseBackTime, req.getMinUseBackTime())
                .le(req.getMaxUseBackTime() != null && !req.getMaxUseBackTime().isEmpty(),
                        CouponUseBack::getUseBackTime, req.getMaxUseBackTime())
                .orderByDesc(CouponUseBack::getUseBackTime);
        Page<CouponUseBack> result = page(page, wrapper);

        List<CouponUseBack> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return PageResult.of(Collections.emptyList(), req.getPageSize().intValue(), 0L, 0L);
        }

        List<Long> couponIds = records.stream()
                .map(CouponUseBack::getCouponId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds).stream()
                .collect(Collectors.toMap(Coupon::getId, c -> c, (a, b) -> a));

        List<CouponUseBackResDTO> list = new ArrayList<>(records.size());
        for (CouponUseBack back : records) {
            CouponUseBackResDTO dto = new CouponUseBackResDTO();
            dto.setId(back.getId());
            dto.setCouponId(back.getCouponId());
            dto.setUserId(back.getUserId());
            dto.setWriteOffTime(back.getWriteOffTime());
            dto.setUseBackTime(back.getUseBackTime());
            Coupon coupon = couponMap.get(back.getCouponId());
            if (coupon != null) {
                dto.setUserName(coupon.getUserName());
                dto.setUserPhone(coupon.getUserPhone());
                dto.setOrdersId(coupon.getOrdersId());
                dto.setActivityId(coupon.getActivityId());
                dto.setCouponName(coupon.getName());
                dto.setDiscountAmount(coupon.getDiscountAmount());
            }
            list.add(dto);
        }
        return PageResult.<CouponUseBackResDTO>builder()
                .list(list)
                .pages(result.getPages())
                .total(result.getTotal())
                .build();
    }
}
