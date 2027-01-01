package com.itxinfei.housekeeping.market.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.market.dto.request.PassApplyReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassApplyResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.PassUserResDTO;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.market.config.MarketConfigReader;
import com.itxinfei.housekeeping.market.mapper.PassTemplateMapper;
import com.itxinfei.housekeeping.market.mapper.PassUserMapper;
import com.itxinfei.housekeeping.market.mapper.PassWriteOffMapper;
import com.itxinfei.housekeeping.market.model.domain.PassTemplate;
import com.itxinfei.housekeeping.market.model.domain.PassUser;
import com.itxinfei.housekeeping.market.model.domain.PassWriteOff;
import com.itxinfei.housekeeping.market.model.dto.request.PassUserPageQueryReqDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassUserLedgerResDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassWriteOffCountDTO;
import com.itxinfei.housekeeping.market.model.dto.response.PassWriteOffResDTO;
import com.itxinfei.housekeeping.market.service.IPassService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 次卡/权益包服务实现（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Service
@Slf4j
public class PassServiceImpl extends ServiceImpl<PassUserMapper, PassUser> implements IPassService {

    /**
     * 可用状态
     */
    private static final int STATUS_AVAILABLE = 0;
    /**
     * 已用完
     */
    private static final int STATUS_USED_UP = 1;
    /**
     * 已过期
     */
    private static final int STATUS_EXPIRED = 2;
    /**
     * 已作废
     */
    private static final int STATUS_VOIDED = 3;
    /**
     * 未删除
     */
    private static final int NOT_DELETED = 0;
    /**
     * 模板启用
     */
    private static final int TEMPLATE_ENABLED = 1;
    /**
     * 参数中心：次卡总开关（1 开，0 关）
     */
    private static final String CONFIG_PASS_ENABLED = "marketing.pass.enabled";

    @Resource
    private PassUserMapper passUserMapper;
    @Resource
    private PassTemplateMapper passTemplateMapper;
    @Resource
    private PassWriteOffMapper passWriteOffMapper;
    @Resource
    private MarketConfigReader configReader;

    @Override
    public List<PassUserResDTO> listByUser(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<PassUser> list = lambdaQuery()
                .eq(PassUser::getUserId, userId)
                .eq(PassUser::getIsDeleted, NOT_DELETED)
                .eq(PassUser::getStatus, STATUS_AVAILABLE)
                .gt(PassUser::getRemainCount, 0)
                .gt(PassUser::getExpireTime, now)
                .orderByDesc(PassUser::getCreateTime)
                .list();
        return BeanUtil.copyToList(list, PassUserResDTO.class);
    }

    @Override
    @Transactional
    public PassApplyResDTO apply(PassApplyReqDTO reqDTO) {
        if (ObjectUtil.isNull(reqDTO) || ObjectUtil.isNull(reqDTO.getPassId())
                || ObjectUtil.isNull(reqDTO.getTotalAmount())) {
            throw new CommonException("次卡核销参数不完整");
        }
        if (configReader.getInt(CONFIG_PASS_ENABLED, null, 1) != 1) {
            throw new CommonException("次卡功能未开启");
        }
        PassUser passUser = passUserMapper.selectById(reqDTO.getPassId());
        if (ObjectUtil.isNull(passUser) || ObjectUtil.notEqual(passUser.getUserId(), reqDTO.getUserId())) {
            throw new CommonException("次卡不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!java.util.Objects.equals(passUser.getStatus(), STATUS_AVAILABLE)
                || passUser.getRemainCount() == null || passUser.getRemainCount() <= 0
                || passUser.getExpireTime() == null || !passUser.getExpireTime().isAfter(now)) {
            throw new CommonException("次卡不可用或已过期");
        }

        // CAS 扣减一次：条件 remain_count > 0 且状态可用
        LambdaUpdateWrapper<PassUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.setSql("remain_count = remain_count - 1")
                .set(PassUser::getUpdateTime, now)
                .eq(PassUser::getId, passUser.getId())
                .eq(PassUser::getUserId, reqDTO.getUserId())
                .eq(PassUser::getStatus, STATUS_AVAILABLE)
                .gt(PassUser::getRemainCount, 0);
        boolean decreased = super.update(updateWrapper);
        if (!decreased) {
            throw new CommonException("次卡次数不足，请刷新后重试");
        }

        // 07 方案拆分（红线：折扣只作用于服务费原价；上门费不参与折扣、随后整免）
        BigDecimal total = reqDTO.getTotalAmount();
        BigDecimal visitFee = reqDTO.getVisitFee() == null ? BigDecimal.ZERO : reqDTO.getVisitFee();
        // 防呆：上门费不得超过订单总额，也不为负
        if (visitFee.compareTo(BigDecimal.ZERO) < 0) {
            visitFee = BigDecimal.ZERO;
        } else if (visitFee.compareTo(total) > 0) {
            visitFee = total;
        }
        BigDecimal origin = total.subtract(visitFee);
        BigDecimal passRate = ObjectUtil.defaultIfNull(passUser.getDiscountRate(), BigDecimal.ONE);
        // S3-A2：阶梯与权益包取优、不叠加（越小的折扣率越优惠）
        BigDecimal tierRate = normalizeRate(reqDTO.getTierRate());
        BigDecimal rate = passRate.min(tierRate);
        BigDecimal serviceDiscount = origin.multiply(BigDecimal.ONE.subtract(rate))
                .setScale(2, RoundingMode.HALF_UP);
        // 免上门费：仅当权益开启时全免本单上门费（不按折扣折算）
        BigDecimal freeVisit = Integer.valueOf(1).equals(passUser.getFreeVisitFee()) ? visitFee : BigDecimal.ZERO;
        BigDecimal discountAmount = serviceDiscount.add(freeVisit);

        PassWriteOff writeOff = new PassWriteOff()
                .setPassUserId(passUser.getId())
                .setOrdersId(reqDTO.getOrdersId())
                .setDiscountAmount(serviceDiscount)
                .setFreeVisitFeeAmount(freeVisit)
                .setIsRollback(NOT_DELETED)
                .setCreateTime(now)
                .setUpdateTime(now);
        passWriteOffMapper.insert(writeOff);
        log.info("次卡核销成功 passId={}, ordersId={}, 阶梯={}, 权益包={}, 生效={}, 折扣={}, 免上门={}",
                passUser.getId(), reqDTO.getOrdersId(), tierRate, passRate, rate, serviceDiscount, freeVisit);
        return new PassApplyResDTO()
                .setDiscountAmount(discountAmount)
                .setFreeVisitFeeAmount(freeVisit)
                // S3-A2：回传生效快照，orders 侧照此落库（对账口径唯一来源）
                .setTierRate(tierRate)
                .setPassRate(passRate)
                .setAppliedRate(rate)
                .setServiceFeeAfter(origin.subtract(serviceDiscount));
    }

    /**
     * 折扣率归一：空值或越界（<0 / >1）回落无折扣 1.0000
     */
    private BigDecimal normalizeRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return rate;
    }

    @Override
    @Transactional
    public void backByOrdersId(Long ordersId) {
        List<PassWriteOff> list = passWriteOffMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PassWriteOff>()
                        .eq(PassWriteOff::getOrdersId, ordersId)
                        .eq(PassWriteOff::getIsRollback, NOT_DELETED));
        if (ObjectUtil.isEmpty(list)) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (PassWriteOff writeOff : list) {
            // 回退次数（不超过总次数），状态恢复可用
            LambdaUpdateWrapper<PassUser> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.setSql("remain_count = LEAST(remain_count + 1, total_count)")
                    .set(PassUser::getStatus, STATUS_AVAILABLE)
                    .set(PassUser::getUpdateTime, now)
                    .eq(PassUser::getId, writeOff.getPassUserId());
            super.update(updateWrapper);
            PassWriteOff update = new PassWriteOff();
            update.setId(writeOff.getId());
            update.setIsRollback(1);
            update.setUpdateTime(now);
            passWriteOffMapper.updateById(update);
        }
    }

    @Override
    @Transactional
    public void grant(Long userId, Long templateId) {
        PassTemplate template = passTemplateMapper.selectById(templateId);
        if (ObjectUtil.isNull(template) || ObjectUtil.notEqual(template.getStatus(), TEMPLATE_ENABLED)) {
            throw new CommonException("次卡模板不存在或未启用");
        }
        int maxActive = configReader.getInt("marketing.pass.maxActivePassPerUser", null, 2);
        Long activeCount = lambdaQuery()
                .eq(PassUser::getUserId, userId)
                .eq(PassUser::getIsDeleted, NOT_DELETED)
                .eq(PassUser::getStatus, STATUS_AVAILABLE)
                .count();
        if (activeCount != null && activeCount >= maxActive) {
            throw new CommonException("该用户持有的可用次卡已达上限");
        }
        LocalDateTime now = LocalDateTime.now();
        Integer validDays = ObjectUtil.defaultIfNull(template.getValidDays(), 30);
        PassUser passUser = new PassUser()
                .setUserId(userId)
                .setTemplateId(template.getId())
                .setTemplateName(template.getName())
                .setTotalCount(template.getTotalCount())
                .setRemainCount(template.getTotalCount())
                .setDiscountRate(template.getDiscountRate())
                // 07 方案：免上门费权益从模板复制快照
                .setFreeVisitFee(template.getFreeVisitFee() == null ? 0 : template.getFreeVisitFee())
                .setExpireTime(now.plusDays(validDays))
                .setStatus(STATUS_AVAILABLE)
                .setIsDeleted(NOT_DELETED)
                .setCreateTime(now)
                .setUpdateTime(now);
        passUserMapper.insert(passUser);
    }

    @Override
    public List<PassTemplate> listTemplates() {
        return passTemplateMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PassTemplate>()
                        .eq(PassTemplate::getIsDeleted, NOT_DELETED)
                        .eq(PassTemplate::getStatus, TEMPLATE_ENABLED)
                        .orderByDesc(PassTemplate::getCreateTime));
    }

    @Override
    public void addTemplate(PassTemplate template) {
        LocalDateTime now = LocalDateTime.now();
        template.setIsDeleted(NOT_DELETED).setCreateTime(now).setUpdateTime(now);
        passTemplateMapper.insert(template);
    }

    @Override
    public void removeTemplate(Long id) {
        PassTemplate update = new PassTemplate();
        update.setId(id).setIsDeleted(1).setUpdateTime(LocalDateTime.now());
        passTemplateMapper.updateById(update);
    }

    @Override
    public PageResult<PassUserLedgerResDTO> ledgerPage(PassUserPageQueryReqDTO reqDTO) {
        LambdaQueryWrapper<PassUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(reqDTO.getUserId()), PassUser::getUserId, reqDTO.getUserId())
                .eq(Objects.nonNull(reqDTO.getTemplateId()), PassUser::getTemplateId, reqDTO.getTemplateId())
                .eq(Objects.nonNull(reqDTO.getStatus()), PassUser::getStatus, reqDTO.getStatus())
                .eq(PassUser::getIsDeleted, NOT_DELETED)
                .orderByDesc(PassUser::getId);
        Page<PassUser> page = baseMapper.selectPage(
                new Page<>(reqDTO.getPageNo().intValue(), reqDTO.getPageSize().intValue()), wrapper);

        List<PassUser> records = page.getRecords();
        if (CollUtil.isEmpty(records)) {
            return PageResult.of(List.of(), reqDTO.getPageSize().intValue(), page.getPages(), page.getTotal());
        }

        // 未回退核销条数：已用次数与它不等说明额度与流水不一致，标记异常
        List<Long> passUserIds = records.stream().map(PassUser::getId).toList();
        Map<Long, Long> unrolledCntMap = passWriteOffMapper.countUnrolledByPassUserIds(passUserIds).stream()
                .collect(Collectors.toMap(PassWriteOffCountDTO::getPassUserId,
                        PassWriteOffCountDTO::getCnt, (a, b) -> b));

        List<PassUserLedgerResDTO> list = records.stream().map(user -> {
            PassUserLedgerResDTO dto = BeanUtil.toBean(user, PassUserLedgerResDTO.class);
            int usedCount = user.getTotalCount() - user.getRemainCount();
            dto.setUsedCount(usedCount);
            dto.setAbnormal(unrolledCntMap.getOrDefault(user.getId(), 0L) != usedCount);
            return dto;
        }).toList();
        return PageResult.of(list, reqDTO.getPageSize().intValue(), page.getPages(), page.getTotal());
    }

    @Override
    public List<PassWriteOffResDTO> listWriteOffs(Long passUserId) {
        List<PassWriteOff> list = passWriteOffMapper.selectList(
                new LambdaQueryWrapper<PassWriteOff>()
                        .eq(PassWriteOff::getPassUserId, passUserId)
                        .orderByDesc(PassWriteOff::getId));
        return BeanUtil.copyToList(list, PassWriteOffResDTO.class);
    }
}
