package com.itxinfei.housekeeping.orders.manager.controller.inner;



import com.itxinfei.housekeeping.api.orders.OrdersServeApi;

//import com.itxinfei.housekeeping.api.orders.dto.response.InstitutionStaffServeCountResDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.InstitutionStaffServeCountResDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.PendingSettleServeResDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.ServeProviderIdResDTO;

import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;

import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;

import java.util.Map;



@RestController

@Tag(name = "内部接口 - 服务单相关接口")

@RequestMapping("/inner/orders-serve")

public class InnerOrdersServeController implements OrdersServeApi {



    @Resource

    private IOrdersServeManagerService ordersServeManagerService;



    @Override

    @GetMapping("/queryServeProviderIdByOrderId/{id}")

    @Operation(summary = "根据订单id查询服务人员/机构id")

    @Parameters({@Parameter(name = "id", description = "订单id", required = true)})

    public ServeProviderIdResDTO queryServeProviderIdByOrderId(@PathVariable("id") Long id) {

        OrdersServe ordersServe = ordersServeManagerService.queryById(id);

        return new ServeProviderIdResDTO(ordersServe.getServeProviderId());

    }



    @Override

    @GetMapping("/countByInstitutionStaffId")

    @Operation(summary = "根据机构服务人员查询服务数量")

    @Parameters({@Parameter(name = "institutionStaffId", description = "机构服务人员id", required = true)})

    public InstitutionStaffServeCountResDTO countByInstitutionStaffId(@RequestParam("institutionStaffId") Long institutionStaffId) {

        return ordersServeManagerService.countByInstitutionStaffId(institutionStaffId);

    }

    @Override
    @GetMapping("/pendingSettle")
    @Operation(summary = "扫描待结算服务单（S4-A3）")
    public List<PendingSettleServeResDTO> listPendingSettle(@RequestParam("saleDeadline") LocalDateTime saleDeadline,
                                                            @RequestParam("limit") Integer limit) {
        return ordersServeManagerService.listPendingSettle(saleDeadline, limit);
    }

    @Override
    @PostMapping("/markSettled")
    @Operation(summary = "批量回写服务单为已结算（S4-A3 闭环）")
    public void markSettled(@RequestParam("serveIds") List<Long> serveIds) {
        ordersServeManagerService.markSettled(serveIds);
    }

    @Override
    @GetMapping("/providerByOrdersId/{ordersId}")
    @Operation(summary = "按订单id查服务单主体（S4-A5 退款扣回用）")
    public ServeProviderIdResDTO queryProviderByOrdersId(@PathVariable("ordersId") Long ordersId) {
        OrdersServe serve = ordersServeManagerService.queryByOrdersId(ordersId);
        if (serve == null) {
            return null;
        }
        return new ServeProviderIdResDTO(serve.getServeProviderId(), serve.getServeProviderType(), serve.getCityCode());
    }

    @Override
    @PostMapping("/extendNewbieStage")
    @Operation(summary = "延长服务者新手期单数（S4-B4）")
    public void extendNewbieStage(@RequestParam("serveProviderId") Long serveProviderId,
                                  @RequestParam(value = "cityCode", required = false) String cityCode) {
        ordersServeManagerService.extendNewbieStage(serveProviderId, cityCode);
    }

}

