package com.itxinfei.housekeeping.trade.controller.inner;

import com.itxinfei.housekeeping.trade.model.domain.ReconciliationDiff;
import com.itxinfei.housekeeping.trade.service.ReconciliationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 对账差异内部接口（GAP-PAY-003）：供运营端核查/导出差异报表。
 *
 * @author itxinfei（心飞为你飞）
 */
@RestController("innerReconciliationController")
@RequestMapping("/inner/reconcile")
@Tag(name = "内部接口 - 对账")
public class ReconciliationController {

    @Resource
    private ReconciliationService reconciliationService;

    @GetMapping("/diff/list")
    @Operation(summary = "查询对账差异列表", description = "按处理状态查询对账差异，默认待处理")
    @Parameter(name = "handleStatus", description = "处理状态：OPEN/RESOLVED/IGNORED，不传查待处理")
    public List<ReconciliationDiff> listDiff(@RequestParam(value = "handleStatus", required = false) String handleStatus,
                                             @RequestParam(value = "limit", required = false) Integer limit) {
        return reconciliationService.listDiff(handleStatus, limit);
    }

    @PostMapping("/diff/handle")
    @Operation(summary = "处理对账差异", description = "标记已处理/忽略并留存复核备注")
    public void handleDiff(@RequestParam("id") Long id,
                           @RequestParam("handleStatus") String handleStatus,
                           @RequestParam(value = "remark", required = false) String remark) {
        reconciliationService.handleDiff(id, handleStatus, remark);
    }
}
