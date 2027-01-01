package com.itxinfei.housekeeping.trade.controller.agency;

import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementDisputeReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementDetailResDTO;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementResDTO;
import com.itxinfei.housekeeping.trade.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 机构端结算单接口（S4-A4，GAP-SET-001）。
 *
 * <p>路径前缀 {@code /agency/settlement}，由网关 trade 路由鉴权后转发；
 * 主体归属以登录主体 id + 机构类型为准。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("trade-agency-settlement")
@RequestMapping("/agency/settlement")
@Tag(name = "机构端-结算单")
public class AgencySettlementController {

    @Resource
    private SettlementService settlementService;

    @GetMapping("/list")
    @Operation(summary = "本机构结算单分页列表")
    public PageResult<SettlementResDTO> list(PageQueryDTO query) {
        return settlementService.pageSubjectSettlements(query, UserContext.currentUserId(), UserType.INSTITUTION);
    }

    @GetMapping("/{id}")
    @Operation(summary = "结算单详情（表头 + 明细）")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public SettlementDetailResDTO detail(@PathVariable("id") Long id) {
        return settlementService.detail(id, UserContext.currentUserId(), UserType.INSTITUTION);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "确认结算单金额")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void confirm(@PathVariable("id") Long id) {
        String operator = UserContext.currentUser() == null ? null : UserContext.currentUser().getName();
        settlementService.confirm(id, UserContext.currentUserId(), UserType.INSTITUTION, operator);
    }

    @PostMapping("/{id}/dispute")
    @Operation(summary = "对结算单提异议（必填原因 + 至少一条争议明细）")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void dispute(@PathVariable("id") Long id, @Validated @RequestBody SettlementDisputeReqDTO req) {
        settlementService.dispute(id, UserContext.currentUserId(), UserType.INSTITUTION, req);
    }
}
