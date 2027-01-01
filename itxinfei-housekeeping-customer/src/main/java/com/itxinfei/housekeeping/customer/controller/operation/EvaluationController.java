package com.itxinfei.housekeeping.customer.controller.operation;



import com.itxinfei.housekeeping.api.customer.dto.request.EvaluationSubmitReqDTO;

import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.customer.model.dto.request.AuditReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAuditReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationOperationPageReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationPageByTargetReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReplyReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.LikeOrCancelReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportPageReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationReportHandleReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationAndOrdersResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationReportResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationTokenDto;

import com.itxinfei.housekeeping.customer.service.EvaluationService;

import com.itxinfei.housekeeping.mvc.utils.UserContext;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * 评价相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 16:14

 **/

@RestController("operationEvaluationController")

@RequestMapping("/operation/evaluation")

@Tag(name = "运营端 - 评价相关接口")

public class EvaluationController {

    @Resource

    private EvaluationService evaluationService;





    @GetMapping("/token")

    @Operation(summary = "获取评价系统token")

    public EvaluationTokenDto getToken() {

        return evaluationService.getEvaluationInfo();

    }


    @GetMapping("/page")

    @Operation(summary = "运营端评价分页查询")

    public PageResult<EvaluationResDTO> page(EvaluationOperationPageReqDTO req) {

        return evaluationService.pageOperation(req);

    }


    @PostMapping("/reply")

    @Operation(summary = "运营端回复评价")

    public void reply(@RequestBody EvaluationReplyReqDTO req) {

        evaluationService.reply(req);

    }


    @DeleteMapping("/{id}")

    @Operation(summary = "运营端删除评价")

    @Parameters({@Parameter(name = "id", description = "评价id", required = true)})

    public void delete(@PathVariable("id") String id) {

        evaluationService.deleteByOperation(id);

    }


    @PostMapping("/audit/{id}")

    @Operation(summary = "运营端审核评价（通过/驳回）")
    @Parameters({@Parameter(name = "id", description = "评价id", required = true)})

    public void audit(@PathVariable("id") String id, @RequestBody EvaluationAuditReqDTO req) {

        evaluationService.audit(id, req);

    }


    @GetMapping("/report/page")

    @Operation(summary = "运营端评价举报分页查询")

    public PageResult<EvaluationReportResDTO> reportPage(EvaluationReportPageReqDTO req) {

        return evaluationService.pageReport(req);

    }


    @PostMapping("/report/handle/{id}")

    @Operation(summary = "运营端处理评价举报（隐藏评价/警告用户或驳回举报）")
    @Parameters({@Parameter(name = "id", description = "举报记录id", required = true)})

    public void handleReport(@PathVariable("id") String id, @RequestBody EvaluationReportHandleReqDTO req) {

        evaluationService.handleReport(id, req);

    }

}

