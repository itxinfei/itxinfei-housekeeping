package com.itxinfei.housekeeping.orders.manager.controller.worker;

import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleReportReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IAfterSaleTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务者端-现场异常上报（复用售后工单，需求文档 26 §2.5）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("workerAfterSaleController")
@Validated
@Tag(name = "服务者端-售后上报")
@RequestMapping("/worker/after-sale")
public class WorkerAfterSaleController {

    @Resource
    private IAfterSaleTicketService afterSaleTicketService;

    @PostMapping("/tickets/report")
    @Operation(summary = "现场异常上报（损坏/加项/质量等），复用证据链照片")
    public AfterSaleTicketSimpleResDTO report(@RequestBody @Valid AfterSaleReportReqDTO reqDTO) {
        return afterSaleTicketService.reportByWorker(reqDTO, UserContext.currentUserId());
    }
}
