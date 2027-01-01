package com.itxinfei.housekeeping.customer.controller.agency;



import com.itxinfei.housekeeping.customer.model.dto.request.AgencyCertificationAuditAddReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.RejectReasonResDTO;

import com.itxinfei.housekeeping.customer.service.IAgencyCertificationAuditService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("agencyAgencyCertificationAuditController")

@RequestMapping("/agency/agency-certification-audit")

@Tag(name = "机构端 - 机构认证审核相关接口")

public class AgencyCertificationAuditController {

    @Resource

    private IAgencyCertificationAuditService agencyCertificationAuditService;



    @PostMapping

    @Operation(summary = "提交认证申请")

    public void auditCertification(@RequestBody AgencyCertificationAuditAddReqDTO agencyCertificationAuditAddReqDTO) {

        agencyCertificationAuditAddReqDTO.setServeProviderId(UserContext.currentUserId());

        agencyCertificationAuditService.applyCertification(agencyCertificationAuditAddReqDTO);

    }



    @GetMapping("/rejectReason")

    @Operation(summary = "查询最新的驳回原因")

    public RejectReasonResDTO queryCurrentUserLastRejectReason() {

        return agencyCertificationAuditService.queryCurrentUserLastRejectReason();

    }

}

