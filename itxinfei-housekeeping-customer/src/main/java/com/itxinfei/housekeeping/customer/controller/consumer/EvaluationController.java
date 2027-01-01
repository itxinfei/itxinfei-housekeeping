package com.itxinfei.housekeeping.customer.controller.consumer;



import com.itxinfei.housekeeping.api.customer.dto.request.EvaluationSubmitReqDTO;

import com.itxinfei.housekeeping.common.annotation.Idempotent;

import com.itxinfei.housekeeping.customer.model.dto.request.AuditReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationAppendReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.EvaluationPageByTargetReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.request.LikeOrCancelReqDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.AllEvaluationSystemInfoResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.BooleanResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationAndOrdersResDTO;

import com.itxinfei.housekeeping.customer.model.dto.response.EvaluationResDTO;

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

@RestController("consumerEvaluationController")

@RequestMapping("/consumer/evaluation")

@Tag(name = "用户端 - 评价相关接口")

public class EvaluationController {

    @Resource

    private EvaluationService evaluationService;



    @PostMapping

    @Operation(summary = "发表评价")

    @Idempotent(keySpel = "#{evaluationSubmitReqDTO.ordersId}", expireSeconds = 30, message = "评价提交处理中，请勿重复点击")

    public BooleanResDTO submit(@RequestBody EvaluationSubmitReqDTO evaluationSubmitReqDTO) {

        evaluationSubmitReqDTO.setCurrentUserInfo(UserContext.currentUser());

        return evaluationService.submit(evaluationSubmitReqDTO);

    }


    @PostMapping("/append")
    @Operation(summary = "追评（首评后 7 日内可追加 1 次）")
    public BooleanResDTO append(@RequestBody EvaluationAppendReqDTO req) {

        return evaluationService.append(req);

    }



    @GetMapping("/pageByTarget")

    @Operation(summary = "根据对象属性分页查询评价列表")

    public List<EvaluationResDTO> pageByTargetId(EvaluationPageByTargetReqDTO evaluationPageByTargetReqDTO) {

        return evaluationService.pageByTarget(evaluationPageByTargetReqDTO);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "删除评价")

    @Parameters({@Parameter(name = "id", description = "评价id", required = true)})

    public void delete(@PathVariable("id") String id) {

        evaluationService.delete(id);

    }



    @PostMapping("/likeOrCancel")

    @Operation(summary = "点赞或取消点赞接口")

    public void likeOrCancel(@RequestBody LikeOrCancelReqDTO likeOrCancelReqDTO) {

        evaluationService.likeOrCancel(likeOrCancelReqDTO);

    }



    @PostMapping("/userReport")

    @Operation(summary = "用户举报")

    public void userReport(@RequestBody AuditReqDTO auditReqDTO) {

        evaluationService.userReport(auditReqDTO);

    }



    @GetMapping("/pageByCurrentUser")

    @Operation(summary = "分页查询当前用户评价列表")

    @Parameters({@Parameter(name = "pageNo", description = "页码，默认为1", example = "1"), @Parameter(name = "pageSize", description = "页面大小，默认为10", example = "10")})

    public List<EvaluationAndOrdersResDTO> pageByCurrentUser(@RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,

                                                             @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {

        return evaluationService.pageByCurrentUser(pageNo, pageSize);

    }



    @GetMapping("/findAllSystemInfo")

    @Operation(summary = "查询评价配置信息")

    public AllEvaluationSystemInfoResDTO findAllSystemInfo() {

        return evaluationService.findAllSystemInfo(UserContext.currentUser());

    }

}

