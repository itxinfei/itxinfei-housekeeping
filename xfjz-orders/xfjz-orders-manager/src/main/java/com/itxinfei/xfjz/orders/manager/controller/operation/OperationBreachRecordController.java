package com.itxinfei.xfjz.orders.manager.controller.operation;

import com.itxinfei.xfjz.common.model.PageResult;
import com.itxinfei.xfjz.orders.manager.model.dto.request.BreachAggregateReqDTO;
import com.itxinfei.xfjz.orders.manager.model.dto.request.BreachRecordPageQueryReqDTO;
import com.itxinfei.xfjz.orders.manager.model.dto.response.BreachAggregateResDTO;
import com.itxinfei.xfjz.orders.manager.model.dto.response.BreachRecordResDTO;
import com.itxinfei.xfjz.orders.manager.service.IBreachRecordService;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端-违约记录（OP-BRK-001）。
 *
 * @author itxinfei
 */
@RestController("operationBreachRecordController")
@Tag(name = "运营端-违约记录")
@RequestMapping("/operation/breach-record")
public class OperationBreachRecordController {

    @Resource
    private IBreachRecordService breachRecordService;

    @GetMapping("/page")
    @Operation(summary = "违约记录分页查询")
    public PageResult<BreachRecordResDTO> page(BreachRecordPageQueryReqDTO req) {
        return breachRecordService.pageQuery(req);
    }

    @GetMapping("/aggregate")
    @Operation(summary = "按服务者聚合违约次数（累计/近30天）")
    public List<BreachAggregateResDTO> aggregate(BreachAggregateReqDTO req) {
        return breachRecordService.aggregate(req);
    }
}
