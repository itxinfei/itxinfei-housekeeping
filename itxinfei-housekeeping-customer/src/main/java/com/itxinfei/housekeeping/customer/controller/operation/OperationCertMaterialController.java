package com.itxinfei.housekeeping.customer.controller.operation;

import com.itxinfei.housekeeping.common.utils.AssertUtils;
import com.itxinfei.housekeeping.customer.model.domain.ProviderCertMaterial;
import com.itxinfei.housekeeping.customer.model.dto.request.CertMaterialVerifyReqDTO;
import com.itxinfei.housekeeping.customer.service.IProviderCertMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 运营端 - 准入材料审核与到期清单（S4-B2）。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("operationCertMaterialController")
@RequestMapping("/operation/cert-material")
@Tag(name = "运营端 - 准入材料审核")
public class OperationCertMaterialController {

    @Resource
    private IProviderCertMaterialService certMaterialService;

    /**
     * 人工审核材料：通过 / 驳回（驳回必填原因）。
     */
    @PutMapping("/verify/{id}")
    @Operation(summary = "审核准入材料")
    public void verify(@PathVariable("id") Long id, @RequestBody CertMaterialVerifyReqDTO req) {
        AssertUtils.isNotNull(req.getApproved(), "审核结果不能为空");
        String operator = com.itxinfei.housekeeping.mvc.utils.UserContext.currentUser() == null
                ? "operation" : com.itxinfei.housekeeping.mvc.utils.UserContext.currentUser().getName();
        certMaterialService.verify(id, req.getApproved(), req.getRejectReason(), operator);
    }

    /**
     * 即将到期 / 已过期的通过材料清单（提醒 + 停单扫描用）。
     */
    @GetMapping("/expiring")
    @Operation(summary = "即将到期/已过期材料清单")
    public List<ProviderCertMaterial> expiring(@RequestParam(value = "remindDays", required = false) Integer remindDays) {
        int days = remindDays == null ? 30 : remindDays;
        return certMaterialService.listExpiring(days, LocalDate.now());
    }
}
