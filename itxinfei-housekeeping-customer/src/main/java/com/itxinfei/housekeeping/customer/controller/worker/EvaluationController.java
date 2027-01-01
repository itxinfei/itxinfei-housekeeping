package com.itxinfei.housekeeping.customer.controller.worker;



import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationPageByTargetReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationAndOrdersResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationResDTO;

import com.itxinfei.housekeeping.customer.service.EvaluationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;

import java.util.List;



/**

 * 评价相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 16:14

 **/

@RestController("workerEvaluationController")

@RequestMapping("/worker/evaluation")

@Tag(name = "服务端 - 评价相关接口")

public class EvaluationController {

    @Resource

    private EvaluationService evaluationService;



    @GetMapping("/pageByCurrentUserAndScoreLevel")

    @Operation(summary = "根据评价等级分页查询当前用户评价列表")

    @Parameters({@Parameter(name = "scoreLevel", description = "评价等级，1差评，2中评，3好评"), @Parameter(name = "pageNo", description = "页码，默认为1", example = "1"), @Parameter(name = "pageSize", description = "页面大小，默认为10", example = "10")})

    public List<EvaluationAndOrdersResDTO> pageByCurrentUserAndScoreLevel(@RequestParam(value = "scoreLevel", required = false) Integer scoreLevel,

                                                                          @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,

                                                                          @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        return evaluationService.pageByCurrentUserAndScoreLevel(scoreLevel,pageNo, pageSize);

    }

}

