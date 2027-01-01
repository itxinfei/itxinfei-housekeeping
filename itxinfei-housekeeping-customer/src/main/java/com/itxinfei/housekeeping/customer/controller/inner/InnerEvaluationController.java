package com.itxinfei.housekeeping.customer.controller.inner;



import com.itxinfei.housekeeping.api.customer.EvaluationApi;

import com.itxinfei.housekeeping.api.customer.dto.request.EvaluationSubmitReqDTO;

import com.itxinfei.housekeeping.api.customer.dto.response.EvaluationScoreResDTO;

import com.itxinfei.housekeeping.customer.service.EvaluationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.util.List;

import java.util.Map;



/**

 * 评价相关接口

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 16:14

 **/

@RestController("innerEvaluationController")

@RequestMapping("/inner/evaluation")

@Tag(name = "内部接口 - 评价相关接口")

public class InnerEvaluationController implements EvaluationApi {

    @Resource

    private EvaluationService evaluationService;



    @Override

    @GetMapping("/queryServeProviderScoreByOrdersId")

    @Operation(summary = "根据订单id列表查询师傅评分")

    public EvaluationScoreResDTO queryServeProviderScoreByOrdersId(@RequestParam("orderIds") List<Long> orderIds) {

        Map<String, Double> scoreMap = evaluationService.queryServeProviderScoreByOrdersId(orderIds);

        return new EvaluationScoreResDTO(scoreMap);

    }



    @Override

    @PostMapping("/autoEvaluate")

    @Operation(summary = "自动评价")

    public void autoEvaluate(@RequestBody EvaluationSubmitReqDTO evaluationSubmitReqDTO) {

        evaluationService.autoEvaluate(evaluationSubmitReqDTO);

    }

}

