package com.itxinfei.xfjz.trade.controller.operation;

import com.itxinfei.xfjz.common.expcetions.BadRequestException;
import com.itxinfei.xfjz.common.expcetions.CommonException;
import com.itxinfei.xfjz.common.model.PageResult;
import com.itxinfei.xfjz.trade.enums.RefundStatusEnum;
import com.itxinfei.xfjz.trade.model.domain.RefundRecord;
import com.itxinfei.xfjz.trade.model.dto.request.RefundRecordPageReqDTO;
import com.itxinfei.xfjz.trade.model.dto.response.RefundRecordResDTO;
import com.itxinfei.xfjz.trade.service.BasicPayService;
import com.itxinfei.xfjz.trade.service.RefundRecordService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端退款记录接口（OP-REF-001）。
 *
 * @author itxinfei
 */
@RestController("operationRefundRecordController")
@RequestMapping("/operation/refund-record")
@Tag(name = "运营端 - 退款记录接口")
public class RefundRecordOperationController {

    @Resource
    private RefundRecordService refundRecordService;

    @Resource
    private BasicPayService basicPayService;

    @GetMapping("/page")
    @Operation(summary = "退款记录分页查询")
    public PageResult<RefundRecordResDTO> page(RefundRecordPageReqDTO req) {
        return refundRecordService.pageOperation(req);
    }

    @PostMapping("/retry/{id}")
    @Operation(summary = "重试失败退款单")
    @Parameters({@Parameter(name = "id", description = "退款记录id", required = true)})
    public void retry(@PathVariable("id") Long id) throws CommonException {
        RefundRecord record = refundRecordService.getById(id);
        if (record == null) {
            throw new BadRequestException("退款记录不存在");
        }
        if (record.getRefundStatus() != RefundStatusEnum.FAIL) {
            throw new BadRequestException("仅失败的退款单可重试");
        }
        basicPayService.refundTrading(record.getTradingOrderNo(), record.getRefundAmount());
    }
}
