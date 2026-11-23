package com.xinfei.market.service.impl;

import cn.hutool.db.DbRuntimeException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.xinfei.api.market.dto.request.CouponUseBackReqDTO;
import com.xinfei.api.market.dto.request.CouponUseReqDTO;
import com.xinfei.api.market.dto.response.AvailableCouponsResDTO;
import com.xinfei.api.market.dto.response.CouponUseResDTO;
import com.xinfei.common.utils.IdUtils;
import com.xinfei.common.expcetions.BadRequestException;
import com.xinfei.common.expcetions.CommonException;
import com.xinfei.common.expcetions.DBException;
import com.xinfei.common.expcetions.ForbiddenOperationException;
import com.xinfei.common.model.PageResult;
import com.xinfei.common.utils.*;
import com.xinfei.market.enums.ActivityStatusEnum;
import com.xinfei.market.enums.CouponStatusEnum;
import com.xinfei.market.mapper.CouponMapper;
import com.xinfei.market.model.domain.Activity;
import com.xinfei.market.model.domain.Coupon;
import com.xinfei.market.model.domain.CouponUseBack;
import com.xinfei.market.model.domain.CouponWriteOff;
import com.xinfei.market.model.dto.request.CouponOperationPageQueryReqDTO;
import com.xinfei.market.model.dto.request.SeizeCouponReqDTO;
import com.xinfei.market.model.dto.response.ActivityInfoResDTO;
import com.xinfei.market.model.dto.response.CouponInfoResDTO;
import com.xinfei.market.service.IActivityService;
import com.xinfei.market.service.ICouponService;
import com.xinfei.market.service.ICouponUseBackService;
import com.xinfei.market.service.ICouponWriteOffService;
import com.xinfei.market.utils.CouponUtils;
import com.xinfei.mvc.utils.UserContext;
import com.xinfei.mysql.utils.PageUtils;
import com.xinfei.redis.utils.RedisSyncQueueUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.xinfei.common.constants.ErrorInfo.Code.SEIZE_COUPON_FAILD;
import static com.xinfei.market.constants.RedisConstants.RedisKey.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author itxinfei
 * @since 2023-09-16
 */
@Service
@Slf4j
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    @Resource(name = "seizeCouponScript")
    private DefaultRedisScript<String> seizeCouponScript;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private IActivityService activityService;

    @Resource
    private ICouponUseBackService couponUseBackService;

    @Resource
    private ICouponWriteOffService couponWriteOffService;

    @Override
    public PageResult<CouponInfoResDTO> queryForPageOfOperation(CouponOperationPageQueryReqDTO couponOperationPageQueryReqDTO) {
        // 1.数据校验
        if (ObjectUtils.isNull(couponOperationPageQueryReqDTO.getActivityId())) {
            throw new BadRequestException("请指定活动");
        }
        // 2.数据查询
        // 分页 排序
        Page<Coupon> couponQueryPage = PageUtils.parsePageQuery(couponOperationPageQueryReqDTO, Coupon.class);
        // 查询条件
        LambdaQueryWrapper<Coupon> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Coupon::getActivityId, couponOperationPageQueryReqDTO.getActivityId());
        // 查询数据
        Page<Coupon> couponPage = baseMapper.selectPage(couponQueryPage, lambdaQueryWrapper);

        // 3.数据转化，并返回
        return PageUtils.toPage(couponPage, CouponInfoResDTO.class);
    }

    @Override
    public List<CouponInfoResDTO> queryForList(Long lastId, Long userId, Integer status) {

        // 1.校验
        if (status > 3 || status < 1) {
            throw new BadRequestException("请求状态不存在");
        }
        // 2.查询准备
        LambdaQueryWrapper<Coupon> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // 查询条件
        lambdaQueryWrapper.eq(Coupon::getStatus, status)
                .eq(Coupon::getUserId, userId)
                .lt(ObjectUtils.isNotNull(lastId), Coupon::getId, lastId);
        // 查询字段
        lambdaQueryWrapper.select(Coupon::getId);
        // 排序
        lambdaQueryWrapper.orderByDesc(Coupon::getId);
        // 查询条数限制
        lambdaQueryWrapper.last(" limit 10 ");
        // 3.查询数据(数据中只含id)
        List<Coupon> couponsOnlyId = baseMapper.selectList(lambdaQueryWrapper);
        //判空
        if (CollUtils.isEmpty(couponsOnlyId)) {
            return new ArrayList<>();
        }

        // 4.获取数据且数据转换
        // 优惠id列表
        List<Long> ids = couponsOnlyId.stream()
                .map(Coupon::getId)
                .collect(Collectors.toList());
        // 获取优惠券数据
        List<Coupon> coupons = baseMapper.selectBatchIds(ids);
        // 数据转换
        return BeanUtils.copyToList(coupons, CouponInfoResDTO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long activityId) {
        lambdaUpdate()
                .set(Coupon::getStatus, CouponStatusEnum.VOIDED.getStatus())
                .eq(Coupon::getActivityId, activityId)
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .update();
    }

    @Override
    public Integer countReceiveNumByActivityId(Long activityId) {
        return lambdaQuery().eq(Coupon::getActivityId, activityId)
                .count().intValue();
    }

    @Override
    public void processExpireCoupon() {
        lambdaUpdate()
                .set(Coupon::getStatus, CouponStatusEnum.INVALID.getStatus())
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .le(Coupon::getValidityTime, DateUtils.now())
                .update();
    }

    @Override
    public List<AvailableCouponsResDTO> getAvailable(BigDecimal totalAmount) {
        Long userId = UserContext.currentUserId();
        LocalDateTime now = DateUtils.now();
        // 未使用、在有效期内的券
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getUserId, userId)
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .gt(Coupon::getValidityTime, now);
        List<Coupon> coupons = baseMapper.selectList(wrapper);
        List<AvailableCouponsResDTO> result = new ArrayList<>();
        for (Coupon coupon : coupons) {
            BigDecimal discount = CouponUtils.calDiscountAmount(coupon, totalAmount);
            // 不满足门槛或无优惠金额的券不展示
            if (discount == null || discount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            AvailableCouponsResDTO dto = new AvailableCouponsResDTO();
            dto.setId(coupon.getId());
            dto.setName(coupon.getName());
            dto.setActivityId(coupon.getActivityId());
            dto.setType(coupon.getType());
            dto.setDiscountRate(coupon.getDiscountRate());
            dto.setDiscountAmount(discount);
            dto.setAmountCondition(coupon.getAmountCondition());
            dto.setValidityTime(coupon.getValidityTime());
            result.add(dto);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponUseResDTO use(CouponUseReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getId() == null || reqDTO.getOrdersId() == null) {
            throw new BadRequestException("优惠券或订单信息缺失");
        }
        Long userId = UserContext.currentUserId();
        Coupon coupon = baseMapper.selectById(reqDTO.getId());
        // 归属校验 + 状态校验
        if (coupon == null) {
            throw new BadRequestException("优惠券不存在");
        }
        if (!userId.equals(coupon.getUserId())) {
            throw new ForbiddenOperationException("不可使用他人优惠券");
        }
        if (!CouponStatusEnum.NO_USE.equals(coupon.getStatus())) {
            throw new BadRequestException("优惠券已使用或已失效");
        }
        LocalDateTime now = DateUtils.now();
        if (coupon.getValidityTime() != null && coupon.getValidityTime().isBefore(now)) {
            throw new BadRequestException("优惠券已过期");
        }
        BigDecimal totalAmount = reqDTO.getTotalAmount() == null ? BigDecimal.ZERO : reqDTO.getTotalAmount();
        BigDecimal discount = CouponUtils.calDiscountAmount(coupon, totalAmount);
        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("未满足优惠券使用门槛");
        }
        // 实付下限保护：优惠后实付不得低于 1 元（marketing.coupon.minPayAmount，需求文档 13 §3.3）
        BigDecimal realPay = totalAmount.subtract(discount);
        if (realPay.compareTo(new BigDecimal("1.00")) < 0) {
            throw new BadRequestException("优惠后实付金额不得低于 1 元");
        }

        // 状态 CAS 置为已使用，防止并发重复核销
        boolean updated = lambdaUpdate()
                .eq(Coupon::getId, coupon.getId())
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .set(Coupon::getStatus, CouponStatusEnum.USED.getStatus())
                .set(Coupon::getUseTime, now)
                .set(Coupon::getOrdersId, String.valueOf(reqDTO.getOrdersId()))
                .update();
        if (!updated) {
            throw new CommonException("优惠券核销失败，请重试");
        }

        // 写核销记录
        CouponWriteOff writeOff = CouponWriteOff.builder()
                .id(IdUtils.getSnowflakeNextId())
                .couponId(coupon.getId())
                .userId(userId)
                .ordersId(reqDTO.getOrdersId())
                .activityId(coupon.getActivityId())
                .writeOffTime(now)
                .writeOffManPhone(coupon.getUserPhone())
                .writeOffManName(coupon.getUserName())
                .build();
        couponWriteOffService.save(writeOff);

        CouponUseResDTO resDTO = new CouponUseResDTO();
        resDTO.setDiscountAmount(discount);
        return resDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void useBack(CouponUseBackReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getId() == null) {
            throw new BadRequestException("优惠券信息缺失");
        }
        Coupon coupon = baseMapper.selectById(reqDTO.getId());
        if (coupon == null) {
            log.warn("[券回退] 优惠券不存在：id={}", reqDTO.getId());
            return;
        }
        // 仅已使用的券可回退；已是未使用则幂等返回
        if (!CouponStatusEnum.USED.equals(coupon.getStatus())) {
            return;
        }
        LocalDateTime now = DateUtils.now();
        boolean updated = lambdaUpdate()
                .eq(Coupon::getId, coupon.getId())
                .eq(Coupon::getStatus, CouponStatusEnum.USED.getStatus())
                .set(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .set(Coupon::getUseTime, null)
                .set(Coupon::getOrdersId, null)
                .update();
        if (!updated) {
            return;
        }
        CouponUseBack useBack = new CouponUseBack();
        useBack.setId(IdUtils.getSnowflakeNextId());
        useBack.setCouponId(coupon.getId());
        useBack.setUserId(coupon.getUserId());
        useBack.setUseBackTime(now);
        useBack.setWriteOffTime(coupon.getUseTime());
        couponUseBackService.save(useBack);
    }
}
