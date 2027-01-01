package com.itxinfei.housekeeping.customer.controller.inner;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.housekeeping.api.customer.DashboardApi;
import com.itxinfei.housekeeping.api.customer.dto.response.DashboardPendingCountResDTO;
import com.itxinfei.housekeeping.customer.enums.CertificationStatusEnum;
import com.itxinfei.housekeeping.customer.mapper.AgencyCertificationMapper;
import com.itxinfei.housekeeping.customer.mapper.EvaluationMapper;
import com.itxinfei.housekeeping.customer.mapper.WorkerCertificationMapper;
import com.itxinfei.housekeeping.customer.model.domain.AgencyCertification;
import com.itxinfei.housekeeping.customer.model.domain.Evaluation;
import com.itxinfei.housekeeping.customer.model.domain.WorkerCertification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口 - 运营看板 customer 域待办计数。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("innerDashboardController")
@Tag(name = "内部接口 - 运营看板待办计数")
public class InnerDashboardController implements DashboardApi {

    @Resource
    private WorkerCertificationMapper workerCertificationMapper;
    @Resource
    private AgencyCertificationMapper agencyCertificationMapper;
    @Resource
    private EvaluationMapper evaluationMapper;

    @Override
    @Operation(summary = "看板待办计数：待审核认证 + 差评待处理")
    public DashboardPendingCountResDTO pendingCounts() {
        // 待审核认证：服务人员 + 机构处于「认证中」的数量
        Long workerPending = workerCertificationMapper.selectCount(
                Wrappers.<WorkerCertification>lambdaQuery()
                        .eq(WorkerCertification::getCertificationStatus, CertificationStatusEnum.PROGRESSING.getStatus()));
        Long agencyPending = agencyCertificationMapper.selectCount(
                Wrappers.<AgencyCertification>lambdaQuery()
                        .eq(AgencyCertification::getCertificationStatus, CertificationStatusEnum.PROGRESSING.getStatus()));
        long pendingCert = (workerPending == null ? 0L : workerPending) + (agencyPending == null ? 0L : agencyPending);

        // 差评待处理：差评、未删除、审核通过，且运营尚未回复跟进（replyContent 为空）
        Long badReviewPending = evaluationMapper.selectCount(
                Wrappers.<Evaluation>lambdaQuery()
                        .eq(Evaluation::getScoreLevel, 1)
                        .eq(Evaluation::getIsDeleted, 0)
                        .eq(Evaluation::getAuditStatus, 1)
                        .and(w -> w.isNull(Evaluation::getReplyContent).or().eq(Evaluation::getReplyContent, "")));

        return new DashboardPendingCountResDTO(pendingCert, badReviewPending == null ? 0L : badReviewPending);
    }
}
