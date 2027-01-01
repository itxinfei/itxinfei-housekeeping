package com.itxinfei.housekeeping.customer.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.housekeeping.api.market.CouponApi;
import com.itxinfei.housekeeping.api.orders.OrdersApi;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.customer.config.CustomerConfigReader;
import com.itxinfei.housekeeping.customer.mapper.CommonUserCancelApplyMapper;
import com.itxinfei.housekeeping.customer.mapper.CommonUserMapper;
import com.itxinfei.housekeeping.customer.model.domain.CommonUser;
import com.itxinfei.housekeeping.customer.model.domain.CommonUserCancelApply;
import com.itxinfei.housekeeping.customer.model.dto.response.CommonUserCancelStatusResDTO;
import com.itxinfei.housekeeping.customer.service.ICommonUserCancelApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 账号注销申请服务实现（CU-AUTH-002）
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class CommonUserCancelApplyServiceImpl implements ICommonUserCancelApplyService {

    /**
     * 账号注销冷静期配置键（参数中心，兜底 30 天）
     */
    private static final String CONFIG_CANCEL_GRACE_DAYS = "account.cancel.graceDays";

    private static final int GRACE_DAYS_FALLBACK = 30;

    @Resource
    private CommonUserCancelApplyMapper cancelApplyMapper;

    @Resource
    private CommonUserMapper commonUserMapper;

    @Resource
    private OrdersApi ordersApi;

    @Resource
    private CouponApi couponApi;

    @Resource
    private CustomerConfigReader customerConfigReader;

    @Override
    public void apply(Long userId) {
        CommonUserCancelApply apply = cancelApplyMapper.selectOne(
                Wrappers.<CommonUserCancelApply>lambdaQuery().eq(CommonUserCancelApply::getUserId, userId));
        // 1.幂等：已在冷静期内，直接返回
        if (apply != null && apply.getStatus() == STATUS_GRACE) {
            StpUtil.logout();
            return;
        }
        if (apply != null && apply.getStatus() == STATUS_CANCELED) {
            throw new BadRequestException("该账号已注销");
        }
        // 2.前置校验：进行中订单（0/100/200/300）
        Integer inProgressCount = ordersApi.countInProgressByUserId(userId);
        if (inProgressCount != null && inProgressCount > 0) {
            throw new BadRequestException("存在进行中的订单，暂不能注销");
        }
        // 3.前置校验：未使用优惠券（或提示作废）
        Integer unusedCouponCount = couponApi.countUnusedByUserId(userId);
        if (unusedCouponCount != null && unusedCouponCount > 0) {
            throw new BadRequestException("账号下还有未使用的优惠券，请先使用或作废后再申请注销");
        }
        // 4.写入/复用注销申请
        LocalDateTime now = LocalDateTime.now();
        int graceDays = customerConfigReader.getInt(CONFIG_CANCEL_GRACE_DAYS, null, GRACE_DAYS_FALLBACK);
        CommonUser user = commonUserMapper.selectById(userId);
        if (apply == null) {
            apply = new CommonUserCancelApply();
        }
        apply.setId(ObjectUtil.isEmpty(apply.getId()) ? IdUtil.getSnowflakeNextId() : apply.getId())
                .setUserId(userId)
                .setNickname(user == null ? null : user.getNickname())
                .setPhone(user == null ? null : user.getPhone())
                .setStatus(STATUS_GRACE)
                .setApplyTime(now)
                .setExecuteTime(now.plusDays(graceDays))
                .setFinishTime(null)
                .setIsDeleted(0)
                .setUpdateTime(now);
        cancelApplyMapper.insertOrUpdate(apply);
        // 5.立即登出当前 token
        StpUtil.logout();
    }

    @Override
    public void revoke(Long userId) {
        CommonUserCancelApply apply = cancelApplyMapper.selectOne(
                Wrappers.<CommonUserCancelApply>lambdaQuery().eq(CommonUserCancelApply::getUserId, userId));
        if (ObjectUtil.isEmpty(apply) || apply.getStatus() != STATUS_GRACE) {
            throw new BadRequestException("当前没有处于冷静期的注销申请");
        }
        apply.setStatus(STATUS_REVOKED).setUpdateTime(LocalDateTime.now());
        cancelApplyMapper.updateById(apply);
    }

    @Override
    public void executeCanceled() {
        // 到期执行的申请，逐条独立处理，单条失败不影响其它
        var list = cancelApplyMapper.selectList(Wrappers.<CommonUserCancelApply>lambdaQuery()
                .eq(CommonUserCancelApply::getStatus, STATUS_GRACE)
                .le(CommonUserCancelApply::getExecuteTime, LocalDateTime.now())
                .eq(CommonUserCancelApply::getIsDeleted, 0));
        for (CommonUserCancelApply apply : list) {
            try {
                executeOne(apply);
            } catch (Exception e) {
                log.error("账号注销执行失败，userId={}", apply.getUserId(), e);
            }
        }
    }

    /**
     * 单条注销：账号逻辑删除 + 敏感信息脱敏（交易/服务记录按合规要求保留，openId 保留以便登录拦截提示）
     */
    @Transactional(rollbackFor = Exception.class)
    public void executeOne(CommonUserCancelApply apply) {
        // 二次确认状态，避免并发重复执行
        CommonUserCancelApply latest = cancelApplyMapper.selectById(apply.getId());
        if (latest == null || latest.getStatus() != STATUS_GRACE) {
            return;
        }
        CommonUser user = new CommonUser();
        user.setId(apply.getUserId());
        user.setIsDeleted(1);
        user.setPhone(null);
        user.setNickname("已注销用户");
        user.setAvatar(null);
        user.setAccountLockReason(null);
        user.setUpdateTime(LocalDateTime.now());
        commonUserMapper.updateById(user);

        latest.setStatus(STATUS_CANCELED)
                .setFinishTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        cancelApplyMapper.updateById(latest);
    }

    @Override
    public CommonUserCancelStatusResDTO getStatus(Long userId) {
        CommonUserCancelApply apply = cancelApplyMapper.selectOne(
                Wrappers.<CommonUserCancelApply>lambdaQuery().eq(CommonUserCancelApply::getUserId, userId));
        if (ObjectUtil.isEmpty(apply)) {
            return new CommonUserCancelStatusResDTO();
        }
        return new CommonUserCancelStatusResDTO()
                .setStatus(apply.getStatus())
                .setExecuteTime(apply.getExecuteTime());
    }
}
