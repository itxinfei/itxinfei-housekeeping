package com.itxinfei.housekeeping.trade.controller.worker;

import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.trade.model.dto.response.SettlementResDTO;
import com.itxinfei.housekeeping.trade.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个体服务者端结算单接口（S4-A4，GAP-SET-001）。
 *
 * <p>路径前缀 {@code /worker/settlement}，主体归属以登录主体 id + 个体类型为准。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("trade-worker-settlement")
@RequestMapping("/worker/settlement")
@Tag(name = "个体端-结算单")
public class WorkerSettlementController {

    @Resource
    private SettlementService settlementService;

    @GetMapping("/list")
    @Operation(summary = "个体收入结算单分页列表")
    public PageResult<SettlementResDTO> list(PageQueryDTO query) {
        return settlementService.pageSubjectSettlements(query, UserContext.currentUserId(), UserType.WORKER);
    }
}
