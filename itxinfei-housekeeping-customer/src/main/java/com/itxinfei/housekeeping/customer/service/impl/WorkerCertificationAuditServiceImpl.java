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
import com.itxinfei.housekeeping.customer.mapper.WorkerCertificationAuditMapper;
import com.itxinfei.housekeeping.customer.model.domain.AgencyCertificationAudit;
import com.itxinfei.housekeeping.customer.model.domain.ServeProvider;
import com.itxinfei.housekeeping.customer.model.domain.WorkerCertification;
import com.itxinfei.housekeeping.customer.model.domain.WorkerCertificationAudit;
import com.itxinfei.housekeeping.customer.model.dto.WorkerCertificationUpdateDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.CertificationAuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.WorkerCertificationAuditAddReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.WorkerCertificationAuditPageQueryReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.RejectReasonResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.WorkerCertificationAuditResDTO;
import com.itxinfei.housekeeping.customer.service.IServeProviderService;
import com.itxinfei.housekeeping.customer.service.IWorkerCertificationAuditService;
import com.itxinfei.housekeeping.customer.service.IWorkerCertificationService;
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
 * 服务人员认证审核表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-06
 */
@Slf4j
@Service
public class WorkerCertificationAuditServiceImpl extends ServiceImpl<WorkerCertificationAuditMapper, WorkerCertificationAudit> implements IWorkerCertificationAuditService {
    @Resource
    private IWorkerCertificationService workerCertificationService;
    @Resource
    private IServeProviderService serveProviderService;
    @Resource
    private NotifySmsApi notifySmsApi;

    /**
     * 服务人员申请资质认证
     *
     * @param workerCertificationAuditAddReqDTO 认证申请请求体
     */
    @Override
    @Transactional
    public void applyCertification(WorkerCertificationAuditAddReqDTO workerCertificationAuditAddReqDTO) {
        // 提交前本地校验：材料完整性 + 身份证格式 + 身份证唯一绑定（实名二要素/人脸核验待供应商接入，见 C-3）
        validateBeforeApply(workerCertificationAuditAddReqDTO);
        //1.新增申请资质认证记录
        WorkerCertificationAudit workerCertificationAudit = BeanUtil.toBean(workerCertificationAuditAddReqDTO, WorkerCertificationAudit.class);
        //默认未审核
        workerCertificationAudit.setAuditStatus(0);
        baseMapper.insert(workerCertificationAudit);
        //查询认证记录
        Long serveProviderId = workerCertificationAuditAddReqDTO.getServeProviderId();
        WorkerCertification workerCertification = workerCertificationService.getById(serveProviderId);
        if(ObjectUtil.isNotNull(workerCertification)){
            //2.将认证信息状态更新为认证中
            workerCertification.setCertificationStatus(CertificationStatusEnum.PROGRESSING.getStatus());//认证中
            workerCertificationService.updateById(workerCertification);
        }else{
            workerCertification = new WorkerCertification();
            workerCertification.setId(serveProviderId);
            workerCertification.setCertificationStatus(CertificationStatusEnum.PROGRESSING.getStatus());//认证中
            workerCertificationService.save(workerCertification);
        }
    }

    /**
     * 提交认证前本地校验：材料完整、身份证格式、身份证号唯一绑定。
     * 仅做本地规则校验，不接公安二要素/人脸核验；供应商接入后在此补充实名真实性校验。
     */
    private void validateBeforeApply(WorkerCertificationAuditAddReqDTO req) {
        if (req == null) {
            throw new BadRequestException("认证信息不能为空");
        }
        if (StringUtils.isEmpty(req.getName())) {
            throw new BadRequestException("姓名不能为空");
        }
        if (StringUtils.isEmpty(req.getIdCardNo())) {
            throw new BadRequestException("身份证号不能为空");
        }
        if (!IdcardUtil.isValidCard(req.getIdCardNo().trim())) {
            throw new BadRequestException("身份证号格式不正确");
        }
        if (StringUtils.isEmpty(req.getFrontImg()) || StringUtils.isEmpty(req.getBackImg())
                || StringUtils.isEmpty(req.getCertificationMaterial())) {
            throw new BadRequestException("请上传完整认证材料（身份证正反面与证明资料）");
        }
        // 同一身份证号最多绑定 1 个服务人员账号，排除本人
        Long boundCount = workerCertificationService.lambdaQuery()
                .eq(WorkerCertification::getIdCardNo, req.getIdCardNo().trim())
                .ne(WorkerCertification::getId, req.getServeProviderId())
                .count();
        if (boundCount != null && boundCount > 0) {
            throw new BadRequestException("该身份证号已绑定其他服务人员账号，疑似重复注册");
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
        LambdaUpdateWrapper<WorkerCertificationAudit> updateWrapper = Wrappers.<WorkerCertificationAudit>lambdaUpdate()
                .eq(WorkerCertificationAudit::getId, id)
                .set(WorkerCertificationAudit::getAuditStatus, 1)//已审核
                .set(WorkerCertificationAudit::getAuditorId, currentUserInfo.getId())//审核人id
                .set(WorkerCertificationAudit::getAuditorName, currentUserInfo.getName())//审核人名称
                .set(WorkerCertificationAudit::getAuditTime, LocalDateTime.now())//审核时间
                .set(WorkerCertificationAudit::getCertificationStatus, certificationAuditReqDTO.getCertificationStatus())//认证状态
                .set(ObjectUtil.isNotEmpty(certificationAuditReqDTO.getRejectReason()), WorkerCertificationAudit::getRejectReason, certificationAuditReqDTO.getRejectReason());//驳回原因
        super.update(updateWrapper);

        //2.更新认证信息，如果认证成功，需要将各认证属性也更新
        WorkerCertificationAudit workerCertificationAudit = baseMapper.selectById(id);
        WorkerCertificationUpdateDTO workerCertificationUpdateDTO = new WorkerCertificationUpdateDTO();
        workerCertificationUpdateDTO.setId(workerCertificationAudit.getServeProviderId());
        workerCertificationUpdateDTO.setCertificationStatus(certificationAuditReqDTO.getCertificationStatus());
        if (ObjectUtil.equal(CertificationStatusEnum.SUCCESS.getStatus(), certificationAuditReqDTO.getCertificationStatus())) {
            //如果认证成功，需要更新服务人员/机构名称
            serveProviderService.updateNameById(workerCertificationAudit.getServeProviderId(), workerCertificationAudit.getName());

            workerCertificationUpdateDTO.setName(workerCertificationAudit.getName());
            workerCertificationUpdateDTO.setIdCardNo(workerCertificationAudit.getIdCardNo());
            workerCertificationUpdateDTO.setFrontImg(workerCertificationAudit.getFrontImg());
            workerCertificationUpdateDTO.setBackImg(workerCertificationAudit.getBackImg());
            workerCertificationUpdateDTO.setCertificationMaterial(workerCertificationAudit.getCertificationMaterial());
            workerCertificationUpdateDTO.setCertificationTime(workerCertificationAudit.getAuditTime());
        }
        workerCertificationService.updateById(workerCertificationUpdateDTO);

        // 认证结果通知（假通道短信）；发送失败不阻断审核主流程
        notifyCertificationResult(workerCertificationAudit,
                certificationAuditReqDTO.getCertificationStatus(),
                certificationAuditReqDTO.getRejectReason());
    }

    /**
     * 认证结果通知（假通道短信）。通知发送失败不阻断审核主流程。
     */
    private void notifyCertificationResult(WorkerCertificationAudit audit, Integer certificationStatus, String rejectReason) {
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
     * @param workerCertificationAuditPageQueryReqDTO 分页查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<WorkerCertificationAuditResDTO> pageQuery(WorkerCertificationAuditPageQueryReqDTO workerCertificationAuditPageQueryReqDTO) {
        Page<WorkerCertificationAudit> page = PageUtils.parsePageQuery(workerCertificationAuditPageQueryReqDTO, WorkerCertificationAudit.class);
        LambdaQueryWrapper<WorkerCertificationAudit> queryWrapper = Wrappers.<WorkerCertificationAudit>lambdaQuery()
                .like(ObjectUtil.isNotEmpty(workerCertificationAuditPageQueryReqDTO.getName()), WorkerCertificationAudit::getName, workerCertificationAuditPageQueryReqDTO.getName())
                .eq(ObjectUtil.isNotEmpty(workerCertificationAuditPageQueryReqDTO.getIdCardNo()), WorkerCertificationAudit::getIdCardNo, workerCertificationAuditPageQueryReqDTO.getIdCardNo())
                .eq(ObjectUtil.isNotEmpty(workerCertificationAuditPageQueryReqDTO.getAuditStatus()), WorkerCertificationAudit::getAuditStatus, workerCertificationAuditPageQueryReqDTO.getAuditStatus())
                .eq(ObjectUtil.isNotEmpty(workerCertificationAuditPageQueryReqDTO.getCertificationStatus()), WorkerCertificationAudit::getCertificationStatus, workerCertificationAuditPageQueryReqDTO.getCertificationStatus());
        Page<WorkerCertificationAudit> result = baseMapper.selectPage(page, queryWrapper);
        return PageUtils.toPage(result, WorkerCertificationAuditResDTO.class);
    }

    /**
     * 查询当前用户最近驳回原因
     *
     * @return 驳回原因
     */
    @Override
    public RejectReasonResDTO queryCurrentUserLastRejectReason() {
        // 不用 last("limit 1")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；改用 selectList 取首张，避免同 provider 多条时 selectOne 抛 TooManyResults
        LambdaQueryWrapper<WorkerCertificationAudit> queryWrapper = Wrappers.<WorkerCertificationAudit>lambdaQuery()
                .eq(WorkerCertificationAudit::getServeProviderId, UserContext.currentUserId())
                .orderByDesc(WorkerCertificationAudit::getCreateTime);
        List<WorkerCertificationAudit> list = baseMapper.selectList(queryWrapper);
        WorkerCertificationAudit workerCertificationAudit = list.isEmpty() ? null : list.get(0);
        return new RejectReasonResDTO(workerCertificationAudit == null ? null : workerCertificationAudit.getRejectReason());
    }
}
