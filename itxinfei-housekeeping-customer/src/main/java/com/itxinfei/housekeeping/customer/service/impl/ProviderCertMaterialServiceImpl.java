package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.customer.enums.CertMaterialTypeEnum;
import com.itxinfei.housekeeping.customer.enums.CertVerifyStatusEnum;
import com.itxinfei.housekeeping.customer.mapper.ProviderCertMaterialMapper;
import com.itxinfei.housekeeping.customer.model.domain.ProviderCertMaterial;
import com.itxinfei.housekeeping.customer.service.IProviderCertMaterialService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 准入材料服务实现（S4-B1）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
public class ProviderCertMaterialServiceImpl extends ServiceImpl<ProviderCertMaterialMapper, ProviderCertMaterial>
        implements IProviderCertMaterialService {

    @Override
    public List<ProviderCertMaterial> listByProvider(Long providerId, Integer certType) {
        LambdaQueryWrapper<ProviderCertMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProviderCertMaterial::getProviderId, providerId)
                .eq(ObjectUtil.isNotEmpty(certType), ProviderCertMaterial::getCertType, certType)
                .orderByDesc(ProviderCertMaterial::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void verify(Long id, boolean approved, String rejectReason, String operator) {
        ProviderCertMaterial material = this.getById(id);
        if (material == null) {
            throw new BadRequestException("材料不存在：" + id);
        }
        material.setVerifyStatus(approved
                ? CertVerifyStatusEnum.APPROVED.getCode()
                : CertVerifyStatusEnum.REJECTED.getCode());
        material.setVerifyBy(operator);
        material.setVerifyAt(LocalDateTime.now());
        material.setRejectReason(approved ? null : rejectReason);
        if (!approved && ObjectUtil.isEmpty(rejectReason)) {
            throw new BadRequestException("驳回必须填写原因");
        }
        this.updateById(material);
    }

    @Override
    public List<ProviderCertMaterial> listExpiring(int remindBeforeDays, LocalDate today) {
        LocalDate remindDeadline = today.plusDays(remindBeforeDays);
        LambdaQueryWrapper<ProviderCertMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProviderCertMaterial::getVerifyStatus, CertVerifyStatusEnum.APPROVED.getCode())
                .isNotNull(ProviderCertMaterial::getExpireAt)
                .le(ProviderCertMaterial::getExpireAt, remindDeadline);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public CertAccessDecision decideAccess(Long providerId, LocalDate today) {
        List<ProviderCertMaterial> materials = listByProvider(providerId, null);
        for (ProviderCertMaterial material : materials) {
            // 驳回：停止可抢单，提示补件原因
            if (CertVerifyStatusEnum.REJECTED.getCode() == material.getVerifyStatus()) {
                String reason = ObjectUtil.isNotEmpty(material.getRejectReason())
                        ? material.getRejectReason() : "材料审核未通过，请补充材料";
                return new CertAccessDecision(false, reason);
            }
            // 已过期：停止可抢单；长期有效（expireAt 为空）跳过
            if (CertVerifyStatusEnum.APPROVED.getCode() == material.getVerifyStatus()
                    && material.getExpireAt() != null && material.getExpireAt().isBefore(today)) {
                CertMaterialTypeEnum type = CertMaterialTypeEnum.of(material.getCertType());
                String typeName = type == null ? "证件" : type.getDescription();
                return new CertAccessDecision(false, typeName + "已过期，请上传新证后恢复接单");
            }
        }
        return new CertAccessDecision(true, null);
    }
}
