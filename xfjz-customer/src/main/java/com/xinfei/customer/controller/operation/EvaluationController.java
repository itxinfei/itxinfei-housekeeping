package com.xinfei.customer.controller.operation;



import com.xinfei.api.customer.dto.request.EvaluationSubmitReqDTO;

import com.xinfei.common.model.CurrentUserInfo;

import com.xinfei.customer.model.dto.request.AuditReqDTO;

import com.xinfei.customer.model.dto.request.EvaluationPageByTargetReqDTO;

import com.xinfei.customer.model.dto.request.LikeOrCancelReqDTO;

import com.xinfei.customer.model.dto.response.EvaluationAndOrdersResDTO;

import com.xinfei.customer.model.dto.response.EvaluationResDTO;

import com.xinfei.customer.model.dto.response.EvaluationTokenDto;

import com.xinfei.customer.service.EvaluationService;

import com.xinfei.mvc.utils.UserContext;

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

 * @author itxinfei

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

}

