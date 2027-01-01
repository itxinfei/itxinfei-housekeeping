package com.itxinfei.housekeeping.market.service.impl;

import cn.hutool.db.DbRuntimeException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.market.dto.request.CompensationCouponReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CompensationCouponResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponShareSnapshotDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponUseResDTO;
import com.itxinfei.housekeeping.api.customer.CommonUserApi;
import com.itxinfei.housekeeping.api.customer.dto.response.CommonUserResDTO;
import com.itxinfei.housekeeping.common.utils.IdUtils;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.expcetions.DBException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.market.enums.ActivityStatusEnum;
import com.itxinfei.housekeeping.market.enums.ActivityTypeEnum;
import com.itxinfei.housekeeping.market.enums.CouponStatusEnum;
import com.itxinfei.housekeeping.market.mapper.ActivityMapper;
import com.itxinfei.housekeeping.market.mapper.CouponMapper;
import com.itxinfei.housekeeping.market.model.domain.Activity;
import com.itxinfei.housekeeping.market.model.domain.Coupon;
import com.itxinfei.housekeeping.market.model.domain.CouponUseBack;
import com.itxinfei.housekeeping.market.model.domain.CouponWriteOff;
import com.itxinfei.housekeeping.market.model.dto.request.CouponOperationPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.CouponVoidReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.SeizeCouponReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.ActivityInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.CouponVoidResultResDTO;
import com.itxinfei.housekeeping.market.service.IActivityService;
import com.itxinfei.housekeeping.market.service.ICouponService;
import com.itxinfei.housekeeping.market.service.ICouponUseBackService;
import com.itxinfei.housekeeping.market.service.ICouponWriteOffService;
import com.itxinfei.housekeeping.market.utils.ActivityScopeUtils;
import com.itxinfei.housekeeping.market.utils.CouponUtils;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.redis.utils.RedisSyncQueueUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.common.constants.ErrorInfo.Code.SEIZE_COUPON_FAILD;
import static com.itxinfei.housekeeping.market.constants.RedisConstants.RedisKey.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-16
 */
@Service
@Slf4j
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    @Resource(name = "seizeCouponScript")
    private DefaultRedisScript<Integer> seizeCouponScript;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private CommonUserApi commonUserApi;

    @Resource
    private IActivityService activityService;

    @Resource
    private ICouponUseBackService couponUseBackService;

    @Resource
    private ICouponWriteOffService couponWriteOffService;

    @Resource
    private com.itxinfei.housekeeping.market.config.MarketConfigReader configReader;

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

        // 1.校验：状态 1 未使用 / 2 已使用 / 3 已失效 / 4 已作废
        if (status == null || status > CouponStatusEnum.VOIDED.getStatus() || status < CouponStatusEnum.NO_USE.getStatus()) {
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
        // 查询条数限制：C 端滚动分页每页条数读参数中心 common.page.listSize，兜底 10
        int listSize = configReader.getInt("common.page.listSize", null, 10);
        // 不用 last(" limit N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        List<Coupon> couponsOnlyId = baseMapper.selectList(lambdaQueryWrapper).stream().limit(listSize).toList();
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
        // 分批更新，避免一次性全表 update 锁大表（GAP-MK-008）；每批条数读参数中心 marketing.coupon.expireScanBatch，默认 1000
        int batchSize = configReader.getInt("marketing.coupon.expireScanBatch", null, 1000);
        LocalDateTime now = DateUtils.now();
        int total = 0;
        while (true) {
            // 只取待过期券 id，按 id 升序分批，避免大结果集
            LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>()
                    .select(Coupon::getId)
                    .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                    .le(Coupon::getValidityTime, now)
                    .orderByAsc(Coupon::getId);
            // 不用 last(" limit N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
            List<Coupon> expired = baseMapper.selectList(wrapper).stream().limit(batchSize).toList();
            if (CollUtils.isEmpty(expired)) {
                break;
            }
            List<Long> ids = expired.stream().map(Coupon::getId).collect(Collectors.toList());
            boolean updated = lambdaUpdate()
                    .set(Coupon::getStatus, CouponStatusEnum.INVALID.getStatus())
                    .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                    .in(Coupon::getId, ids)
                    .update();
            if (updated) {
                total += ids.size();
            }
            // 本批不足 batchSize，说明已无更多过期券
            if (ids.size() < batchSize) {
                break;
            }
        }
        log.info("[券过期清理] 本次处理过期券 {} 张", total);
    }

    @Override
    public List<AvailableCouponsResDTO> getAvailable(BigDecimal totalAmount, String cityCode, Long serveItemId) {
        Long userId = UserContext.currentUserId();
        LocalDateTime now = DateUtils.now();
        // 未使用、在有效期内的券
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getUserId, userId)
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .gt(Coupon::getValidityTime, now);
        List<Coupon> coupons = baseMapper.selectList(wrapper);
        // 批量加载活动适用范围，避免逐券查库（GAP-MK-006）
        List<Long> activityIds = coupons.stream().map(Coupon::getActivityId).distinct().collect(Collectors.toList());
        Map<Long, Activity> activityMap = new HashMap<>();
        if (!activityIds.isEmpty()) {
            activityMapper.selectBatchIds(activityIds)
                    .forEach(a -> activityMap.put(a.getId(), a));
        }
        List<AvailableCouponsResDTO> result = new ArrayList<>();
        for (Coupon coupon : coupons) {
            Activity activity = activityMap.get(coupon.getActivityId());
            // 活动不存在或不匹配当前城市/服务项范围的券不展示
            if (activity == null || !ActivityScopeUtils.matchScope(activity, cityCode, serveItemId)) {
                continue;
            }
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
        // 活动适用范围兜底校验：城市/服务项不匹配则不可核销（GAP-MK-006）
        Activity activity = activityMapper.selectById(coupon.getActivityId());
        if (activity == null || !ActivityScopeUtils.matchScope(activity, reqDTO.getCityCode(), reqDTO.getServeItemId())) {
            throw new BadRequestException("该优惠券不适用于当前城市或服务项");
        }

        // 状态 CAS 置为已使用，防止并发重复核销
        boolean updated = lambdaUpdate()
                .eq(Coupon::getId, coupon.getId())
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .set(Coupon::getStatus, CouponStatusEnum.USED.getStatus())
                .set(Coupon::getUseTime, now)
                .set(Coupon::getOrdersId, String.valueOf(reqDTO.getOrdersId()))
                // 实抵额落库：支付成功时快照 coupon_paid 的权威来源
                .set(Coupon::getUsedAmount, discount)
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
    public void useBackByOrdersId(Long ordersId) {
        if (ordersId == null) {
            return;
        }
        List<Coupon> usedCoupons = lambdaQuery()
                .eq(Coupon::getOrdersId, String.valueOf(ordersId))
                .eq(Coupon::getStatus, CouponStatusEnum.USED.getStatus())
                .list();
        for (Coupon coupon : usedCoupons) {
            CouponUseBackReqDTO backReq = new CouponUseBackReqDTO();
            backReq.setId(coupon.getId());
            backReq.setOrdersId(ordersId);
            backReq.setUserId(coupon.getUserId());
            useBack(backReq);
        }
    }

    @Override
    public Integer countUnusedByUserId(Long userId) {
        // 未使用 + 未逻辑删除；过期未使用的券不影响注销校验口径（由调用方提示）
        return Math.toIntExact(lambdaQuery()
                .eq(Coupon::getUserId, userId)
                .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                .eq(Coupon::getIsDeleted, 0)
                .count());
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
                // 回退即清空实抵额，避免下次误用旧值
                .set(Coupon::getUsedAmount, null)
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

    @Override
    public void seizeCoupon(Long activityId, String cityCode) {
        if (ObjectUtils.isNull(activityId)) {
            throw new BadRequestException("活动信息缺失");
        }
        Long userId = UserContext.currentUserId();
        if (ObjectUtils.isNull(userId)) {
            throw new ForbiddenOperationException("请先登录");
        }
        // 1.活动存在性 / 状态 / 发放窗口校验
        Activity activity = activityMapper.selectById(activityId);
        if (ObjectUtils.isNull(activity)) {
            throw new BadRequestException("活动不存在");
        }
        if (!ActivityStatusEnum.DISTRIBUTING.equals(activity.getStatus())
                && !ActivityStatusEnum.NO_DISTRIBUTE.equals(activity.getStatus())) {
            throw new BadRequestException("活动已结束或已作废");
        }
        LocalDateTime now = DateUtils.now();
        if (activity.getDistributeStartTime() != null && now.isBefore(activity.getDistributeStartTime())) {
            throw new BadRequestException("活动尚未开始");
        }
        if (activity.getDistributeEndTime() != null && now.isAfter(activity.getDistributeEndTime())) {
            throw new BadRequestException("活动已结束");
        }
        // 城市范围校验：传入城市编码时按活动城市范围过滤；未传则放行（地址簿暂无 cityCode，见 GAP-MK-006 口径）
        if (StringUtils.isNotEmpty(cityCode) && !ActivityScopeUtils.matchCity(activity, cityCode)) {
            throw new BadRequestException("该活动仅限指定城市参与");
        }

        // 2.Lua 预扣库存 + 防重复领取 + 写同步队列
        int index = (int) (activityId % 10);
        String stockKey = String.format(COUPON_RESOURCE_STOCK, index);
        String seizeListKey = String.format(COUPON_SEIZE_LIST, activityId, index);
        String queueKey = RedisSyncQueueUtils.getQueueRedisKey(COUPON_SEIZE_SYNC_QUEUE_NAME, index);
        // KEYS[1] 同步队列, KEYS[2] 库存 Hash, KEYS[3] 已领记录 Hash；ARGV[1]=活动id, ARGV[2]=用户id
        Object execute = redisTemplate.execute(seizeCouponScript,
                new GenericJackson2JsonRedisSerializer(), new GenericJackson2JsonRedisSerializer(),
                Arrays.asList(queueKey, stockKey, seizeListKey),
                String.valueOf(activityId), String.valueOf(userId));
        if (execute == null) {
            throw new CommonException(SEIZE_COUPON_FAILD, "抢券失败，请重试");
        }
        long result = NumberUtils.parseLong(execute.toString());
        if (result == -1) {
            throw new CommonException(SEIZE_COUPON_FAILD, "您已领取过该活动优惠券");
        }
        if (result == -2) {
            throw new CommonException(SEIZE_COUPON_FAILD, "优惠券已被抢光");
        }
        if (result < 0) {
            throw new CommonException(SEIZE_COUPON_FAILD, "抢券失败，请重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSeizedCoupon(Long activityId, Long userId) {
        if (ObjectUtils.isNull(activityId) || ObjectUtils.isNull(userId)) {
            log.warn("[抢券落库] 参数缺失 activityId={}, userId={}", activityId, userId);
            return;
        }
        Activity activity = activityMapper.selectById(activityId);
        if (ObjectUtils.isNull(activity)) {
            log.warn("[抢券落库] 活动不存在 activityId={}", activityId);
            return;
        }
        // 幂等：同人同活动仅落一张未使用券
        long existed = lambdaQuery()
                .eq(Coupon::getUserId, userId)
                .eq(Coupon::getActivityId, activityId)
                .count();
        if (existed > 0) {
            log.info("[抢券落库] 券已存在，幂等跳过 userId={}, activityId={}", userId, activityId);
            return;
        }
        // 用户昵称/手机号：Feign 失败不阻断落库，仅留空
        String nickname = null;
        String phone = null;
        try {
            CommonUserResDTO userResDTO = commonUserApi.findById(userId);
            if (ObjectUtils.isNotNull(userResDTO)) {
                nickname = userResDTO.getNickname();
                phone = userResDTO.getPhone();
            }
        } catch (Exception e) {
            log.warn("[抢券落库] 查询用户信息失败，使用空昵称/手机号 userId={}, err={}", userId, e.getMessage());
        }

        LocalDateTime now = DateUtils.now();
        LocalDateTime validityTime = now;
        if (activity.getValidityDays() != null && activity.getValidityDays() > 0) {
            validityTime = now.plusDays(activity.getValidityDays());
        }
        Coupon coupon = new Coupon();
        coupon.setId(IdUtils.getSnowflakeNextId());
        coupon.setName(activity.getName());
        coupon.setUserId(userId);
        coupon.setUserName(nickname);
        coupon.setUserPhone(phone);
        coupon.setActivityId(activityId);
        coupon.setType(activity.getType());
        coupon.setDiscountRate(activity.getDiscountRate());
        coupon.setDiscountAmount(activity.getDiscountAmount());
        coupon.setAmountCondition(activity.getAmountCondition());
        coupon.setValidityTime(validityTime);
        coupon.setStatus(CouponStatusEnum.NO_USE.getStatus());
        // 发行方随活动：机构活动发机构券；历史活动无来源时兼容为平台券并告警
        Integer sourceType = activity.getSourceType();
        if (ObjectUtils.isNotNull(sourceType) && sourceType == 2) {
            coupon.setIssuerType(2);
            coupon.setIssuerId(activity.getInstitutionId());
        } else {
            if (ObjectUtils.isNotNull(sourceType)) {
                log.warn("[抢券落库] 活动来源缺失，按平台券处理 activityId={}", activityId);
            }
            coupon.setIssuerType(1);
        }
        coupon.setCreateTime(now);
        coupon.setUpdateTime(now);
        save(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CompensationCouponResDTO grantCompensationCoupon(CompensationCouponReqDTO reqDTO) {
        if (reqDTO == null || reqDTO.getUserId() == null) {
            throw new BadRequestException("受赠用户缺失");
        }
        BigDecimal discountAmount = reqDTO.getDiscountAmount();
        if (discountAmount == null || discountAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("补偿券面额必须大于 0");
        }
        if (reqDTO.getActivityId() == null) {
            throw new BadRequestException("补偿活动id缺失");
        }
        Long userId = reqDTO.getUserId();
        Long ordersId = reqDTO.getOrdersId();

        // 幂等：同一用户同一来源订单已有未使用补偿券，直接返回，避免重复发放
        if (ordersId != null) {
            List<Coupon> existedList = lambdaQuery()
                    .eq(Coupon::getUserId, userId)
                    .eq(Coupon::getOrdersId, String.valueOf(ordersId))
                    .eq(Coupon::getStatus, CouponStatusEnum.NO_USE.getStatus())
                    // 不用 last("limit 1")：全局分页拦截器会再追加 LIMIT，叠加成非法 SQL
                    .list();
            if (!existedList.isEmpty()) {
                return toCompensationRes(existedList.get(0));
            }
        }

        Activity activity = activityMapper.selectById(reqDTO.getActivityId());
        if (activity == null) {
            throw new BadRequestException("补偿活动不存在：" + reqDTO.getActivityId());
        }

        // 用户昵称/手机号：Feign 失败不阻断落库，仅留空
        String nickname = null;
        String phone = null;
        try {
            CommonUserResDTO userResDTO = commonUserApi.findById(userId);
            if (ObjectUtils.isNotNull(userResDTO)) {
                nickname = userResDTO.getNickname();
                phone = userResDTO.getPhone();
            }
        } catch (Exception e) {
            log.warn("[补偿赠券] 查询用户信息失败，使用空昵称/手机号 userId={}, err={}", userId, e.getMessage());
        }

        LocalDateTime now = DateUtils.now();
        int validityDays = resolveValidityDays(reqDTO.getValidityDays(), activity.getValidityDays());
        LocalDateTime validityTime = now.plusDays(validityDays);

        String name = reqDTO.getName();
        if (name == null || name.trim().isEmpty()) {
            name = activity.getName() == null ? "平台补偿券" : activity.getName();
        }

        Coupon coupon = new Coupon();
        coupon.setId(IdUtils.getSnowflakeNextId());
        coupon.setName(name);
        coupon.setUserId(userId);
        coupon.setUserName(nickname);
        coupon.setUserPhone(phone);
        coupon.setActivityId(activity.getId());
        coupon.setType(ActivityTypeEnum.AMOUNT_DISCOUNT.getType());
        coupon.setDiscountRate(0);
        coupon.setDiscountAmount(discountAmount);
        coupon.setAmountCondition(BigDecimal.ZERO);
        coupon.setValidityTime(validityTime);
        coupon.setStatus(CouponStatusEnum.NO_USE.getStatus());
        coupon.setOrdersId(ordersId == null ? null : String.valueOf(ordersId));
        // 补偿券继承活动发行方；历史活动无来源时兼容为平台券并告警
        Integer sourceType = activity.getSourceType();
        if (ObjectUtils.isNotNull(sourceType) && sourceType == 2) {
            coupon.setIssuerType(2);
            coupon.setIssuerId(activity.getInstitutionId());
        } else {
            if (ObjectUtils.isNotNull(sourceType)) {
                log.warn("[补偿赠券] 活动来源缺失，按平台券处理 activityId={}", activity.getId());
            }
            coupon.setIssuerType(1);
        }
        coupon.setCreateTime(now);
        coupon.setUpdateTime(now);
        save(coupon);

        log.info("[补偿赠券] 发放成功 userId={} ordersId={} amount={} couponId={}",
                userId, ordersId, discountAmount, coupon.getId());
        return toCompensationRes(coupon);
    }

    @Override
    public CouponShareSnapshotDTO getShareSnapshotByOrdersId(Long ordersId) {
        if (ObjectUtils.isNull(ordersId)) {
            return null;
        }
        // 不用 last(limit)：全局分页拦截器会再追加 LIMIT，叠加成非法 SQL（同 foundations P0-2 教训）
        List<Coupon> coupons = lambdaQuery()
                .eq(Coupon::getOrdersId, String.valueOf(ordersId))
                .eq(Coupon::getStatus, CouponStatusEnum.USED.getStatus())
                .list();
        if (coupons.size() > 1) {
            log.warn("[券分摊] 同单存在多张已核销券，本期按首张处理 ordersId={}, size={}", ordersId, coupons.size());
        }
        return toShareSnapshot(coupons.isEmpty() ? null : coupons.get(0));
    }

    @Override
    public CouponShareSnapshotDTO getShareSnapshotById(Long id) {
        if (ObjectUtils.isNull(id)) {
            return null;
        }
        return toShareSnapshot(baseMapper.selectById(id));
    }

    /**
     * 券实体转分摊快照；发行方缺失时兼容为平台券（结算红线：不得读当前配置）
     */
    private CouponShareSnapshotDTO toShareSnapshot(Coupon coupon) {
        if (coupon == null) {
            return null;
        }
        CouponShareSnapshotDTO dto = new CouponShareSnapshotDTO();
        dto.setCouponId(coupon.getId());
        dto.setActivityId(coupon.getActivityId());
        dto.setIssuerType(ObjectUtils.isNull(coupon.getIssuerType()) ? 1 : coupon.getIssuerType());
        dto.setIssuerId(coupon.getIssuerId());
        dto.setUsedAmount(coupon.getUsedAmount());
        dto.setStatus(coupon.getStatus());
        return dto;
    }

    /**
     * 有效期天数：请求传入优先；否则取活动模板；再兜底 30 天。
     */
    private int resolveValidityDays(Integer reqValidityDays, Integer activityValidityDays) {
        if (reqValidityDays != null && reqValidityDays > 0) {
            return reqValidityDays;
        }
        if (activityValidityDays != null && activityValidityDays > 0) {
            return activityValidityDays;
        }
        return 30;
    }

    private CompensationCouponResDTO toCompensationRes(Coupon coupon) {
        CompensationCouponResDTO resDTO = new CompensationCouponResDTO();
        resDTO.setCouponId(coupon.getId());
        resDTO.setDiscountAmount(coupon.getDiscountAmount());
        resDTO.setValidityTime(coupon.getValidityTime());
        return resDTO;
    }

    /**
     * 运营端手动作废优惠券（OP-CPN-003）：仅未使用券可作废，逐条校验并收集失败明细。
     */
    @Override
    public CouponVoidResultResDTO voidCoupons(CouponVoidReqDTO req) {
        CouponVoidResultResDTO result = new CouponVoidResultResDTO();
        List<Long> ids = req.getIds();
        String reason = req.getReason().trim();
        CurrentUserInfo currentUser = UserContext.currentUser();
        String operatorId = ObjectUtils.isNull(currentUser) ? null : String.valueOf(currentUser.getId());
        String operatorName = ObjectUtils.isNull(currentUser) ? null : currentUser.getName();
        LocalDateTime now = DateUtils.now();

        for (Long id : ids) {
            if (ObjectUtils.isNull(id)) {
                continue;
            }
            Coupon coupon = this.getById(id);
            if (ObjectUtils.isNull(coupon) || (coupon.getIsDeleted() != null && coupon.getIsDeleted() == 1)) {
                addVoidFail(result, id, "券不存在或已删除");
                continue;
            }
            if (coupon.getStatus() == null || coupon.getStatus() != CouponStatusEnum.NO_USE.getStatus()) {
                addVoidFail(result, id, "当前状态不可作废，仅未使用券可作废");
                continue;
            }
            coupon.setStatus(CouponStatusEnum.VOIDED.getStatus());
            coupon.setVoidReason(reason);
            coupon.setVoidBy(operatorId);
            coupon.setVoidName(operatorName);
            coupon.setVoidTime(now);
            this.updateById(coupon);
            result.setSuccessCount(result.getSuccessCount() + 1);
        }
        return result;
    }

    private void addVoidFail(CouponVoidResultResDTO result, Long id, String reason) {
        CouponVoidResultResDTO.FailItem item = new CouponVoidResultResDTO.FailItem();
        item.setId(id);
        item.setReason(reason);
        result.getFailList().add(item);
    }
}
