package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.publics.NotifySmsApi;
import com.itxinfei.housekeeping.api.publics.dto.request.NotifySmsSendReqDTO;
import com.itxinfei.housekeeping.common.enums.EnableStatusEnum;
import com.itxinfei.housekeeping.common.enums.NotifySmsTypeEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.customer.enums.CertificationStatusEnum;
import com.itxinfei.housekeeping.customer.mapper.AgencyCertificationAuditMapper;
import com.itxinfei.housekeeping.customer.model.domain.AgencyCertification;
import com.itxinfei.housekeeping.customer.model.domain.AgencyCertificationAudit;
import com.itxinfei.housekeeping.customer.model.domain.ServeProvider;
import com.itxinfei.housekeeping.customer.model.domain.WorkerCertification;
import com.itxinfei.housekeeping.customer.model.dto.AgencyCertificationUpdateDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.AgencyCertificationAuditAddReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.AgencyCertificationAuditPageQueryReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.CertificationAuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.AgencyCertificationAuditResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.RejectReasonResDTO;
import com.itxinfei.housekeeping.customer.service.IAgencyCertificationAuditService;
import com.itxinfei.housekeeping.customer.service.IAgencyCertificationService;
import com.itxinfei.housekeeping.customer.service.IServeProviderService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 机构认证审核表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-06
 */
@Slf4j
@Service
public class AgencyCertificationAuditServiceImpl extends ServiceImpl<AgencyCertificationAuditMapper, AgencyCertificationAudit> implements IAgencyCertificationAuditService {
    @Resource
    private IAgencyCertificationService agencyCertificationService;
    @Resource
    private IServeProviderService serveProviderService;
    @Resource
    private NotifySmsApi notifySmsApi;

    /**
     * 机构申请资质认证
     *
     * @param agencyCertificationAuditAddReqDTO 认证申请请求体
     */
    @Override
    @Transactional
    public void applyCertification(AgencyCertificationAuditAddReqDTO agencyCertificationAuditAddReqDTO) {
        // 提交前本地校验：材料完整性 + 法人身份证格式（实名二要素/人脸核验待供应商接入，见 C-3）
        validateBeforeApply(agencyCertificationAuditAddReqDTO);
        //1.新增申请资质认证记录
        AgencyCertificationAudit agencyCertificationAudit = BeanUtil.toBean(agencyCertificationAuditAddReqDTO, AgencyCertificationAudit.class);
        baseMapper.insert(agencyCertificationAudit);
        //查询认证记录
        Long serveProviderId = agencyCertificationAuditAddReqDTO.getServeProviderId();
        AgencyCertification agencyCertification = agencyCertificationService.getById(serveProviderId);

        if(ObjectUtil.isNotNull(agencyCertification)){
            //2.将认证信息状态更新为认证中
            agencyCertification.setCertificationStatus(CertificationStatusEnum.PROGRESSING.getStatus());//认证中
            agencyCertificationService.updateById(agencyCertification);
        }else{
            agencyCertification = new AgencyCertification();
            agencyCertification.setId(serveProviderId);
            agencyCertification.setCertificationStatus(CertificationStatusEnum.PROGRESSING.getStatus());//认证中
            agencyCertificationService.save(agencyCertification);
        }

    }

    /**
     * 提交机构认证前本地校验：材料完整、法人身份证格式。
     * 法人身份证号不做跨机构唯一限制；实名真实性核验待供应商接入后补充。
     */
    private void validateBeforeApply(AgencyCertificationAuditAddReqDTO req) {
        if (req == null) {
            throw new BadRequestException("认证信息不能为空");
        }
        if (StringUtils.isEmpty(req.getName())) {
            throw new BadRequestException("企业名称不能为空");
        }
        if (StringUtils.isEmpty(req.getIdNumber())) {
            throw new BadRequestException("统一社会信用代码不能为空");
        }
        if (StringUtils.isEmpty(req.getLegalPersonName())) {
            throw new BadRequestException("法人姓名不能为空");
        }
        if (StringUtils.isEmpty(req.getLegalPersonIdCardNo())) {
            throw new BadRequestException("法人身份证号不能为空");
        }
        if (!IdcardUtil.isValidCard(req.getLegalPersonIdCardNo().trim())) {
            throw new BadRequestException("法人身份证号格式不正确");
        }
        if (StringUtils.isEmpty(req.getBusinessLicense())) {
            throw new BadRequestException("请上传营业执照");
        }
    }

    /**
     * 审核认证信息
     *
     * @param id                       申请记录id
     * @param certificationAuditReqDTO 审核请求
     */
    @Override
    @Transactional
    public void auditCertification(Long id, CertificationAuditReqDTO certificationAuditReqDTO) {
        //1.更新申请记录
        CurrentUserInfo currentUserInfo = UserContext.currentUser();
        LambdaUpdateWrapper<AgencyCertificationAudit> updateWrapper = Wrappers.<AgencyCertificationAudit>lambdaUpdate()
                .eq(AgencyCertificationAudit::getId, id)
                .set(AgencyCertificationAudit::getAuditStatus, EnableStatusEnum.ENABLE.getStatus())
                .set(AgencyCertificationAudit::getAuditorId, currentUserInfo.getId())
                .set(AgencyCertificationAudit::getAuditorName, currentUserInfo.getName())
                .set(AgencyCertificationAudit::getAuditTime, LocalDateTime.now())
                .set(AgencyCertificationAudit::getCertificationStatus, certificationAuditReqDTO.getCertificationStatus())
                .set(ObjectUtil.isNotEmpty(certificationAuditReqDTO.getRejectReason()), AgencyCertificationAudit::getRejectReason, certificationAuditReqDTO.getRejectReason());
        super.update(updateWrapper);

        //2.更新认证信息，如果认证成功，需要将各认证属性也更新
        AgencyCertificationAudit agencyCertificationAudit = baseMapper.selectById(id);
        AgencyCertificationUpdateDTO agencyCertificationUpdateDTO = new AgencyCertificationUpdateDTO();
        agencyCertificationUpdateDTO.setId(agencyCertificationAudit.getServeProviderId());
        agencyCertificationUpdateDTO.setCertificationStatus(certificationAuditReqDTO.getCertificationStatus());
        if (ObjectUtil.equal(CertificationStatusEnum.SUCCESS.getStatus(), certificationAuditReqDTO.getCertificationStatus())) {
            //如果认证成功，需要更新服务人员/机构名称
            serveProviderService.updateNameById(agencyCertificationAudit.getServeProviderId(), agencyCertificationAudit.getName());

            agencyCertificationUpdateDTO.setName(agencyCertificationAudit.getName());
            agencyCertificationUpdateDTO.setIdNumber(agencyCertificationAudit.getIdNumber());
            agencyCertificationUpdateDTO.setLegalPersonName(agencyCertificationAudit.getLegalPersonName());
            agencyCertificationUpdateDTO.setLegalPersonIdCardNo(agencyCertificationAudit.getLegalPersonIdCardNo());
            agencyCertificationUpdateDTO.setBusinessLicense(agencyCertificationAudit.getBusinessLicense());
            agencyCertificationUpdateDTO.setCertificationTime(agencyCertificationAudit.getAuditTime());
        }
        agencyCertificationService.updateByServeProviderId(agencyCertificationUpdateDTO);

        // 认证结果通知（假通道短信）；发送失败不阻断审核主流程
        notifyCertificationResult(agencyCertificationAudit,
                certificationAuditReqDTO.getCertificationStatus(),
                certificationAuditReqDTO.getRejectReason());
    }

    /**
     * 认证结果通知（假通道短信）。通知发送失败不阻断审核主流程。
     */
    private void notifyCertificationResult(AgencyCertificationAudit audit, Integer certificationStatus, String rejectReason) {
        if (audit == null || audit.getServeProviderId() == null) {
            return;
        }
        try {
            ServeProvider provider = serveProviderService.findById(audit.getServeProviderId());
            if (provider == null || StringUtils.isEmpty(provider.getPhone())) {
                return;
            }
            boolean success = CertificationStatusEnum.SUCCESS.getStatus() == certificationStatus;
            Map<String, Object> params = new HashMap<>();
            params.put("result", success ? "审核通过" : "审核未通过");
            params.put("reason", success ? "欢迎加入心飞家政"
                    : (StringUtils.isEmpty(rejectReason) ? "请补充材料后重新提交" : rejectReason));
            NotifySmsSendReqDTO req = new NotifySmsSendReqDTO();
            req.setPhone(provider.getPhone());
            req.setType(NotifySmsTypeEnum.CERT_RESULT.getCode());
            req.setParams(params);
            notifySmsApi.send(req);
        } catch (Exception e) {
            log.warn("认证结果通知短信发送失败，不阻断审核：serveProviderId={}", audit.getServeProviderId(), e);
        }
    }

    /**
     * 分页查询
     *
     * @param agencyCertificationAuditPageQueryReqDTO 分页查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<AgencyCertificationAuditResDTO> pageQuery(AgencyCertificationAuditPageQueryReqDTO agencyCertificationAuditPageQueryReqDTO) {
        Page<AgencyCertificationAudit> page = PageUtils.parsePageQuery(agencyCertificationAuditPageQueryReqDTO, AgencyCertificationAudit.class);
        LambdaQueryWrapper<AgencyCertificationAudit> queryWrapper = Wrappers.<AgencyCertificationAudit>lambdaQuery()
                .like(ObjectUtil.isNotEmpty(agencyCertificationAuditPageQueryReqDTO.getName()), AgencyCertificationAudit::getName, agencyCertificationAuditPageQueryReqDTO.getName())
                .like(ObjectUtil.isNotEmpty(agencyCertificationAuditPageQueryReqDTO.getLegalPersonName()), AgencyCertificationAudit::getLegalPersonName, agencyCertificationAuditPageQueryReqDTO.getLegalPersonName())
                .eq(ObjectUtil.isNotEmpty(agencyCertificationAuditPageQueryReqDTO.getAuditStatus()), AgencyCertificationAudit::getAuditStatus, agencyCertificationAuditPageQueryReqDTO.getAuditStatus())
                .eq(ObjectUtil.isNotEmpty(agencyCertificationAuditPageQueryReqDTO.getCertificationStatus()), AgencyCertificationAudit::getCertificationStatus, agencyCertificationAuditPageQueryReqDTO.getCertificationStatus());
        Page<AgencyCertificationAudit> result = baseMapper.selectPage(page, queryWrapper);
        return PageUtils.toPage(result, AgencyCertificationAuditResDTO.class);
    }

    /**
     * 查询当前用户最近驳回原因
     *
     * @return 驳回原因
     */
    @Override
    public RejectReasonResDTO queryCurrentUserLastRejectReason() {
        // 不用 last("limit 1")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；改用 selectList 取首张，避免同 provider 多条时 selectOne 抛 TooManyResults
        LambdaQueryWrapper<AgencyCertificationAudit> queryWrapper = Wrappers.<AgencyCertificationAudit>lambdaQuery()
                .eq(AgencyCertificationAudit::getServeProviderId, UserContext.currentUserId())
                .orderByDesc(AgencyCertificationAudit::getCreateTime);
        List<AgencyCertificationAudit> list = baseMapper.selectList(queryWrapper);
        AgencyCertificationAudit agencyCertificationAudit = list.isEmpty() ? null : list.get(0);
        return new RejectReasonResDTO(agencyCertificationAudit == null ? null : agencyCertificationAudit.getRejectReason());
    }
}
