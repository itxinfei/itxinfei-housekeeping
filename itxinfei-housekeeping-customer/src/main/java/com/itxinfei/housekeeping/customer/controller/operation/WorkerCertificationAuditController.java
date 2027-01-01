package com.itxinfei.housekeeping.customer.controller.operation;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.CertificationAuditReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.WorkerCertificationAuditPageQueryReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.WorkerCertificationAuditResDTO;

import com.itxinfei.housekeeping.customer.service.IWorkerCertificationAuditService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("operationWorkerCertificationAuditController")

@RequestMapping("/operation/worker-certification-audit")

@Tag(name = "运营端 - 服务人员认证审核相关接口")

public class WorkerCertificationAuditController {



    @Resource

    private IWorkerCertificationAuditService workerCertificationAuditService;



    @GetMapping("/page")

    @Operation(summary = "服务人员认证审核信息分页查询")

    public PageResult<WorkerCertificationAuditResDTO> page(WorkerCertificationAuditPageQueryReqDTO workerCertificationAuditPageQueryReqDTO) {

        return workerCertificationAuditService.pageQuery(workerCertificationAuditPageQueryReqDTO);

    }



    @PutMapping("/audit/{id}")

    @Operation(summary = "审核服务人员认证信息")

    @Parameters({@Parameter(name = "id", description = "认证申请id", required = true)})

    public void auditCertification(@PathVariable("id") Long id, CertificationAuditReqDTO certificationAuditReqDTO) {

        workerCertificationAuditService.auditCertification(id, certificationAuditReqDTO);

    }

}

