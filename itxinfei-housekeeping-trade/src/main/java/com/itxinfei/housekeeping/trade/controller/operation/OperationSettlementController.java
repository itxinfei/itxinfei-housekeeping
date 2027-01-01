package com.itxinfei.housekeeping.trade.controller.operation;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementAdjustReqDTO;
import com.itxinfei.housekeeping.trade.model.dto.request.SettlementPayReqDTO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端结算单接口（S4-A4，GAP-SET-001）。
 *
 * <p>路径前缀 {@code /operation/settlement}；打款仅已确认单、归档仅已打款单；
 * 已确认及之后金额不可改，调整只能在待确认/有异议单上进行。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("trade-operation-settlement")
@RequestMapping("/operation/settlement")
@Tag(name = "运营端-结算单")
public class OperationSettlementController {

    @Resource
    private SettlementService settlementService;

    @GetMapping
    @Operation(summary = "运营结算单分页列表，可按状态/主体类型筛选")
    @Parameter(name = "status", description = "状态：2 待确认 3 已确认 4 已打款 5 已归档 6 有异议")
    @Parameter(name = "subjectType", description = "主体类型：2 个体 / 3 机构")
    public PageResult<SettlementResDTO> list(PageQueryDTO query,
                                             @RequestParam(value = "status", required = false) Integer status,
                                             @RequestParam(value = "subjectType", required = false) Integer subjectType) {
        return settlementService.pageOperationSettlements(query, status, subjectType);
    }

    @GetMapping("/{id}")
    @Operation(summary = "运营结算单详情（表头 + 明细），跳过主体归属校验")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public SettlementDetailResDTO detail(@PathVariable("id") Long id) {
        return settlementService.detail(id, null, null);
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "打款登记：回填凭证号/时间/操作人，金额须等于应结净额")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void pay(@PathVariable("id") Long id, @Validated @RequestBody SettlementPayReqDTO req) {
        settlementService.registerPay(id, req);
    }

    @PostMapping("/{id}/adjust")
    @Operation(summary = "人工调整：必填原因，生成 item_type=4 调整明细并回写净额")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void adjust(@PathVariable("id") Long id, @Validated @RequestBody SettlementAdjustReqDTO req) {
        settlementService.adjust(id, req);
    }

    @PostMapping("/{id}/archive")
    @Operation(summary = "归档：仅已打款结算单可归档")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void archive(@PathVariable("id") Long id) {
        settlementService.archive(id);
    }

    @PostMapping("/{id}/dispute/resolve")
    @Operation(summary = "运营处理异议：认错回待确认，不认写回复")
    @Parameter(name = "id", description = "结算单 id", required = true)
    public void resolveDispute(@PathVariable("id") Long id,
                               @RequestParam("reply") String reply,
                               @RequestParam("accepted") boolean accepted) {
        settlementService.resolveDispute(id, reply, accepted);
    }
}
