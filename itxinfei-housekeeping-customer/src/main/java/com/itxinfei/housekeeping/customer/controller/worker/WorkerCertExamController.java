package com.itxinfei.housekeeping.customer.controller.worker;

import com.itxinfei.housekeeping.customer.model.dto.request.CertExamSubmitReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertAccessStatusResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.CertExamSubmitResDTO;
import com.itxinfei.housekeeping.customer.service.ICertExamService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 服务端 - 准入考试与准入状态（S4-B3）。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("workerCertExamController")
@RequestMapping("/worker/cert")
@Tag(name = "服务端 - 准入考试与状态")
public class WorkerCertExamController {

    @Resource
    private ICertExamService certExamService;

    @GetMapping("/exams")
    @Operation(summary = "我可参加的考试与被拦截原因")
    public List<CertExamResDTO> listExams() {
        return certExamService.listMyExams(UserContext.currentUserId());
    }

    @PostMapping("/exam/{id}/submit")
    @Operation(summary = "交卷（返回分数与是否通过）")
    public CertExamSubmitResDTO submit(@PathVariable("id") Long id, @RequestBody CertExamSubmitReqDTO req) {
        return certExamService.submit(UserContext.currentUserId(), id, req);
    }

    @GetMapping("/status")
    @Operation(summary = "准入状态总览（缺什么/哪项过期/差几单）")
    public CertAccessStatusResDTO status() {
        return certExamService.accessStatus(UserContext.currentUserId());
    }
}
