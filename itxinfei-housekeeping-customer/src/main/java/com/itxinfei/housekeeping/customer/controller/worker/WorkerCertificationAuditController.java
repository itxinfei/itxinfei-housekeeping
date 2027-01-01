package com.itxinfei.housekeeping.customer.controller.worker;



import com.itxinfei.housekeeping.customer.model.dto.request.WorkerCertificationAuditAddReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.RejectReasonResDTO;

import com.itxinfei.housekeeping.customer.service.IWorkerCertificationAuditService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("workerWorkerCertificationAuditController")

@RequestMapping("/worker/worker-certification-audit")

@Tag(name = "服务端 - 服务人员认证审核相关接口")

public class WorkerCertificationAuditController {



    @Resource

    private IWorkerCertificationAuditService workerCertificationAuditService;



    @PostMapping

    @Operation(summary = "提交认证申请")

    public void auditCertification(@RequestBody WorkerCertificationAuditAddReqDTO workerCertificationAuditAddReqDTO) {

        workerCertificationAuditAddReqDTO.setServeProviderId(UserContext.currentUserId());

        workerCertificationAuditService.applyCertification(workerCertificationAuditAddReqDTO);

    }



    @GetMapping("/rejectReason")

    @Operation(summary = "查询最新的驳回原因")

    public RejectReasonResDTO queryCurrentUserLastRejectReason() {

        return workerCertificationAuditService.queryCurrentUserLastRejectReason();

    }

}

