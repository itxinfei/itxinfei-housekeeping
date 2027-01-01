package com.itxinfei.housekeeping.orders.manager.controller.operation;

import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSalePageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleReplyReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.AfterSaleResolveReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.AfterSaleTicketSimpleResDTO;
import com.itxinfei.housekeeping.orders.manager.service.IAfterSaleTicketService;
import io.swagger.v3.oas.annotations.Operation;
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
 * 运营端-售后工单池（需求文档 26 §2.5）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@RestController("operationAfterSaleController")
@Validated
@Tag(name = "运营端-售后工单池")
@RequestMapping("/operation/after-sale/tickets")
public class OperationAfterSaleController {

    @Resource
    private IAfterSaleTicketService afterSaleTicketService;

    @GetMapping("/page")
    @Operation(summary = "工单池列表（支持状态/类型/城市/超时筛选）")
    public PageResult<AfterSaleTicketSimpleResDTO> page(AfterSalePageQueryReqDTO reqDTO) {
        return afterSaleTicketService.pageForOperation(reqDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "运营查看工单详情")
    public AfterSaleTicketResDTO detail(@PathVariable("id") Long id) {
        // 运营视角不校验归属，复用当前用户 id 通过服务层构造
        return afterSaleTicketService.detailForOperation(id);
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "受理工单（写受理人并启动首响 SLA）")
    public void accept(@PathVariable("id") Long id) {
        CurrentUserInfo currentUser = UserContext.currentUser();
        afterSaleTicketService.accept(id,
                currentUser == null ? null : currentUser.getId(),
                currentUser == null ? null : currentUser.getName());
    }

    @PostMapping("/{id}/reply")
    @Operation(summary = "回复或索要材料")
    public void reply(@PathVariable("id") Long id, @RequestBody @Valid AfterSaleReplyReqDTO reqDTO) {
        CurrentUserInfo currentUser = UserContext.currentUser();
        afterSaleTicketService.reply(id, reqDTO,
                currentUser == null ? null : currentUser.getId(),
                currentUser == null ? null : currentUser.getName());
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "结案（重做/退款/补偿/驳回/无责）")
    public void resolve(@PathVariable("id") Long id, @RequestBody @Valid AfterSaleResolveReqDTO reqDTO) {
        CurrentUserInfo currentUser = UserContext.currentUser();
        afterSaleTicketService.resolve(id, reqDTO,
                currentUser == null ? null : currentUser.getId(),
                currentUser == null ? null : currentUser.getName());
    }
}
