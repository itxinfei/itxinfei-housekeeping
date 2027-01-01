package com.itxinfei.housekeeping.orders.manager.controller.consumer;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleCreateReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSalePageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleSupplementReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IAfterSaleTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端-售后工单（需求文档 26 §2.5）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("consumerAfterSaleController")
@Validated
@Tag(name = "用户端-售后工单")
@RequestMapping("/consumer/after-sale/tickets")
public class ConsumerAfterSaleController {

    @Resource
    private IAfterSaleTicketService afterSaleTicketService;

    @PostMapping
    @Operation(summary = "创建售后工单；同单同类型已有未结案工单时返回原工单号")
    public AfterSaleTicketSimpleResDTO create(@RequestBody @Valid AfterSaleCreateReqDTO reqDTO) {
        return afterSaleTicketService.createConsumerTicket(reqDTO, UserContext.currentUserId());
    }

    @GetMapping("/page")
    @Operation(summary = "我的售后工单列表")
    public PageResult<AfterSaleTicketSimpleResDTO> page(AfterSalePageQueryReqDTO reqDTO) {
        return afterSaleTicketService.pageForConsumer(UserContext.currentUserId(), reqDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "售后工单详情")
    @Parameters({@Parameter(name = "id", description = "工单id", required = true)})
    public AfterSaleTicketResDTO detail(@PathVariable("id") Long id) {
        return afterSaleTicketService.detailForConsumer(id, UserContext.currentUserId());
    }

    @PostMapping("/{id}/supplement")
    @Operation(summary = "补充材料（仅待客户补充状态）")
    public void supplement(@PathVariable("id") Long id, @RequestBody @Valid AfterSaleSupplementReqDTO reqDTO) {
        afterSaleTicketService.supplement(id, UserContext.currentUserId(), reqDTO);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "撤回工单（仅待受理状态）")
    public void cancel(@PathVariable("id") Long id) {
        afterSaleTicketService.cancel(id, UserContext.currentUserId());
    }
}
