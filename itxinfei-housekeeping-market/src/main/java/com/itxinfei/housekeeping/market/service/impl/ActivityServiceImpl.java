package com.itxinfei.housekeeping.market.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.market.constants.TabTypeConstants;
import com.itxinfei.housekeeping.market.enums.ActivityStatusEnum;
import com.itxinfei.housekeeping.market.mapper.ActivityMapper;
import com.itxinfei.housekeeping.market.model.domain.Activity;
import com.itxinfei.housekeeping.market.model.dto.request.ActivityQueryForPageReqDTO;
import com.itxinfei.housekeeping.market.model.dto.request.ActivitySaveReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.ActivityInfoResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.SeizeCouponInfoResDTO;
import com.itxinfei.housekeeping.market.service.IActivityService;
import com.itxinfei.housekeeping.market.service.ICouponService;
import com.itxinfei.housekeeping.market.service.ICouponWriteOffService;
import com.itxinfei.housekeeping.market.utils.ActivityScopeUtils;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.market.constants.RedisConstants.RedisKey.*;
import static com.itxinfei.housekeeping.market.enums.ActivityStatusEnum.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-16
 */
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
    private static final int MILLION = 1000000;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private ICouponService couponService;

    @Resource
    private ICouponWriteOffService couponWriteOffService;

    @Override
    public PageResult<ActivityInfoResDTO> queryForPage(ActivityQueryForPageReqDTO activityQueryForPageReqDTO) {
        LocalDateTime now = DateUtils.now();
        // 1.查询准备
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // 查询条件
        lambdaQueryWrapper.eq(ObjectUtils.isNotNull(activityQueryForPageReqDTO.getId()), Activity::getId, activityQueryForPageReqDTO.getId())
                .like(StringUtils.isNotEmpty(activityQueryForPageReqDTO.getName()), Activity::getName, activityQueryForPageReqDTO.getName())
                .eq(ObjectUtils.isNotNull(activityQueryForPageReqDTO.getType()), Activity::getType, activityQueryForPageReqDTO.getType())
                .eq(ObjectUtils.isNotNull(activityQueryForPageReqDTO.getStatus()), Activity::getStatus, activityQueryForPageReqDTO.getStatus());

        // 排序
        lambdaQueryWrapper.orderByDesc(Activity::getId);
        // 分页
        Page<Activity> activityPage = new Page<>(activityQueryForPageReqDTO.getPageNo().intValue(), activityQueryForPageReqDTO.getPageSize().intValue());
        activityPage = baseMapper.selectPage(activityPage, lambdaQueryWrapper);
        return PageUtils.toPage(activityPage, ActivityInfoResDTO.class);
    }

    @Override
    public ActivityInfoResDTO queryById(Long id) {
        // 1.获取活动
        Activity activity = baseMapper.selectById(id);
        // 判空
        if (activity == null) {
            return new ActivityInfoResDTO();
        }
        // 2.数据转换，并返回信息
        ActivityInfoResDTO activityInfoResDTO = BeanUtils.toBean(activity, ActivityInfoResDTO.class);
        // 设置状态
//        activityInfoResDTO.setStatus(getStatus(activity.getDistributeStartTime(), activity.getDistributeEndTime(), activity.getStatus()));
        // 3.领取数量：按 coupon 表实际落库计数，不限量活动（totalNum=0）不再恒为 0（GAP-MK-007）
        Integer receiveNum = couponService.countReceiveNumByActivityId(activity.getId());
        activityInfoResDTO.setReceiveNum(NumberUtils.null2Zero(receiveNum));
        // 4.核销量
        Integer writeOffNum = couponWriteOffService.countByActivityId(id);
        activityInfoResDTO.setWriteOffNum(NumberUtils.null2Zero(writeOffNum));
        // 5.回填适用范围列表（GAP-MK-006）
        activityInfoResDTO.setCityCodes(ActivityScopeUtils.split(activity.getCityCodes()));
        activityInfoResDTO.setServeItemIds(ActivityScopeUtils.splitLong(activity.getServeItemIds()));

        //
        return activityInfoResDTO;
    }

    @Override
    public void save(ActivitySaveReqDTO activitySaveReqDTO) {
        // 1.逻辑校验
        activitySaveReqDTO.check();
        boolean isCreate = ObjectUtils.isNull(activitySaveReqDTO.getId());
        // 2.活动数据组装
        Activity activity = BeanUtils.toBean(activitySaveReqDTO, Activity.class);
        // 适用范围：列表转逗号分隔串落库；空=全城/全服务项通用（GAP-MK-006）
        activity.setCityCodes(ActivityScopeUtils.join(activitySaveReqDTO.getCityCodes()));
        activity.setServeItemIds(ActivityScopeUtils.join(activitySaveReqDTO.getServeItemIds()));

        if (isCreate) {
            // 2.1.新增：状态待生效，库存等于发放总量
            activity.setId(IdUtils.getSnowflakeNextId());
            activity.setStatus(NO_DISTRIBUTE.getStatus());
            activity.setStockNum(activitySaveReqDTO.getTotalNum());
        } else {
            // 2.2.修改：保留原状态与已发库存，不把进行中活动打回待生效、不虚增库存（GAP-MK-004）
            Activity oldActivity = baseMapper.selectById(activitySaveReqDTO.getId());
            if (ObjectUtils.isNull(oldActivity)) {
                throw new BadRequestException("活动不存在");
            }
            activity.setStatus(oldActivity.getStatus());
            activity.setCreateTime(oldActivity.getCreateTime());
            // 来源/发行机构：请求未回传时保留原值，避免编辑平台字段时误清机构属性
            if (ObjectUtils.isNull(activity.getSourceType())) {
                activity.setSourceType(oldActivity.getSourceType());
            }
            if (ObjectUtils.isNull(activity.getInstitutionId())) {
                activity.setInstitutionId(oldActivity.getInstitutionId());
            }
            // 已领取数量 = 总量 - 剩余库存；总量上调时差额补入库存，下调时库存不低于 0
            Integer oldTotal = NumberUtils.null2Zero(oldActivity.getTotalNum());
            Integer oldStock = NumberUtils.null2Zero(oldActivity.getStockNum());
            Integer newTotal = NumberUtils.null2Zero(activitySaveReqDTO.getTotalNum());
            int received = Math.max(oldTotal - oldStock, 0);
            int newStock = Math.max(newTotal - received, 0);
            activity.setStockNum(newStock);
        }
        // 3.保存
        saveOrUpdate(activity);
    }


    @Override
    public void updateStatus() {
        LocalDateTime now = DateUtils.now();
        // 1.更新已经进行中的状态
        lambdaUpdate()
                .set(Activity::getStatus, ActivityStatusEnum.DISTRIBUTING.getStatus())//更新活动状态为进行中
                .eq(Activity::getStatus, NO_DISTRIBUTE)//检索待生效的活动
                .le(Activity::getDistributeStartTime, now)//活动开始时间小于等于当前时间
                .gt(Activity::getDistributeEndTime,now)//活动结束时间大于当前时间
                .update();
        // 2.更新已经结束的
        lambdaUpdate()
                .set(Activity::getStatus, LOSE_EFFICACY.getStatus())//更新活动状态为已失效
                .in(Activity::getStatus, Arrays.asList(DISTRIBUTING.getStatus(), NO_DISTRIBUTE.getStatus()))//检索待生效及进行中的活动
                .lt(Activity::getDistributeEndTime, now)//活动结束时间小于当前时间
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        // 1.活动作废
        boolean update = lambdaUpdate()
                .set(Activity::getStatus, ActivityStatusEnum.VOIDED.getStatus())
                .eq(Activity::getId, id)
                .in(Activity::getStatus, Arrays.asList(NO_DISTRIBUTE.getStatus(), DISTRIBUTING.getStatus()))
                .update();
        if(!update) {
            return;
        }
        // 2.未使用优惠券作废
        couponService.revoke(id);

    }

    @Override
    public List<SeizeCouponInfoResDTO> queryAvailableList(String cityCode) {
        LocalDateTime now = DateUtils.now();
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        // 待生效 / 进行中，且在发放时间窗口内；已失效、作废不展示
        wrapper.in(Activity::getStatus, NO_DISTRIBUTE.getStatus(), DISTRIBUTING.getStatus())
                .le(Activity::getDistributeStartTime, now)
                .gt(Activity::getDistributeEndTime, now)
                .orderByDesc(Activity::getId);
        List<Activity> activities = baseMapper.selectList(wrapper);
        // 传入城市编码时按活动城市范围过滤；未传则全量展示（地址簿暂无 cityCode，见 GAP-MK-006 口径）
        boolean filterByCity = StringUtils.isNotEmpty(cityCode);
        return activities.stream()
                .filter(a -> !filterByCity || ActivityScopeUtils.matchCity(a, cityCode))
                .map(activity -> {
                    SeizeCouponInfoResDTO dto = BeanUtils.toBean(activity, SeizeCouponInfoResDTO.class);
                    dto.setId(activity.getId());
                    dto.setRemainNum(NumberUtils.null2Zero(activity.getStockNum()));
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    public void preHeatStock() {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Activity::getStatus, NO_DISTRIBUTE.getStatus(), DISTRIBUTING.getStatus());
        List<Activity> activities = baseMapper.selectList(wrapper);
        activities.forEach(activity -> {
            int index = (int) (activity.getId() % 10);
            String stockKey = String.format(COUPON_RESOURCE_STOCK, index);
            // 库存不存在才写入，避免覆盖运行中已扣减的库存；无限量(totalNum=0)不预热库存
            if (ObjectUtils.isNotNull(activity.getTotalNum()) && activity.getTotalNum() > 0) {
                redisTemplate.opsForHash().putIfAbsent(stockKey, activity.getId(), NumberUtils.null2Zero(activity.getStockNum()));
            }
        });
    }

}
