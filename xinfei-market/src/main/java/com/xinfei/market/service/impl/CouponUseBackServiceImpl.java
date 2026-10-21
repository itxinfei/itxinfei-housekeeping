package com.xinfei.market.service.impl;

import com.xinfei.common.utils.DateUtils;
import com.xinfei.common.utils.IdUtils;
import com.xinfei.market.model.domain.CouponUseBack;
import com.xinfei.market.mapper.CouponUseBackMapper;
import com.xinfei.market.service.ICouponUseBackService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * <p>
 * 优惠券使用回退记录 服务实现类
 * </p>
 *
 * @author itcast
 * @since 2023-09-18
 */
@Service
public class CouponUseBackServiceImpl extends ServiceImpl<CouponUseBackMapper, CouponUseBack> implements ICouponUseBackService {

}
