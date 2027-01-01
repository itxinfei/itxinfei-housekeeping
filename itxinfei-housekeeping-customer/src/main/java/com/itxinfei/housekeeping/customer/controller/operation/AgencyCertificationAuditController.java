package com.itxinfei.housekeeping.customer.controller.operation;



import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.AgencyCertificationAuditPageQueryReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.CertificationAuditReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.AgencyCertificationAuditResDTO;

import com.itxinfei.housekeeping.customer.service.IAgencyCertificationAuditService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("operationAgencyCertificationAuditController")

@RequestMapping("/operation/agency-certification-audit")

@Tag(name = "运营端 - 机构认证审核相关接口")

public class AgencyCertificationAuditController {



    @Resource

    private IAgencyCertificationAuditService agencyCertificationAuditService;



    @GetMapping("/page")

    @Operation(summary = "机构认证审核信息分页查询")

    public PageResult<AgencyCertificationAuditResDTO> page(AgencyCertificationAuditPageQueryReqDTO agencyCertificationAuditPageQueryReqDTO) {

        return agencyCertificationAuditService.pageQuery(agencyCertificationAuditPageQueryReqDTO);

    }



    @PutMapping("/audit/{id}")

    @Operation(summary = "审核机构认证信息")

    @Parameters({@Parameter(name = "id", description = "认证申请id", required = true)})

    public void auditCertification(@PathVariable("id") Long id, CertificationAuditReqDTO certificationAuditReqDTO) {

        agencyCertificationAuditService.auditCertification(id, certificationAuditReqDTO);

    }

}

