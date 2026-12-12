package com.itxinfei.housekeeping.api.orders;



import com.itxinfei.housekeeping.api.orders.dto.response.InstitutionStaffServeCountResDTO;

import com.itxinfei.housekeeping.api.orders.dto.response.PendingSettleServeResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.ServeProviderIdResDTO;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import com.itxinfei.housekeeping.utils.MyQueryMapEncoder;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;



import java.util.List;

import java.util.Map;



@FeignClient(contextId = "itxinfei-housekeeping-orders-manager", value = "itxinfei-housekeeping-orders-manager", path = "/orders-manager/inner/orders-serve", configuration = MyQueryMapEncoder.class)

public interface OrdersServeApi {



    /**

     * 根据订单id查询服务人员/机构id

     *

     * @param id 订单id

     * @return 服务人员/机构id

     */

    @GetMapping("/queryServeProviderIdByOrderId/{id}")

    ServeProviderIdResDTO queryServeProviderIdByOrderId(@PathVariable("id") Long id);



    /**

     * 根据机构服务人员id查询服务数量

     *

     * @param institutionStaffId 机构服务人员id

     * @return 服务数量

     */

    @GetMapping("/countByInstitutionStaffId")

    InstitutionStaffServeCountResDTO countByInstitutionStaffId(@RequestParam("institutionStaffId") Long institutionStaffId);

    /**
     * 扫描待结算服务单：服务完成、完结时间早于售后期截止线、尚未结算（S4-A3）
     *
     * @param saleDeadline 售后期截止线（完成时间早于该时间才计入）
     * @param limit        单次上限
     * @return 待结算服务单列表
     */
    @GetMapping("/pendingSettle")
    List<PendingSettleServeResDTO> listPendingSettle(@RequestParam("saleDeadline") LocalDateTime saleDeadline,
                                                      @RequestParam("limit") Integer limit);

    /**
     * 结算出单成功后批量回写服务单为已结算（settlementStatus=2，S4-A3 闭环）。
     *
     * @param serveIds 服务单 id 列表
     */
    @PostMapping("/markSettled")
    void markSettled(@RequestParam("serveIds") List<Long> serveIds);

    /**
     * 按订单 id 查服务单主体（S4-A5 退款扣回定位结算主体用）。
     *
     * @param ordersId 订单 id
     * @return 主体信息，查不到返回 null
     */
    @GetMapping("/providerByOrdersId/{ordersId}")
    ServeProviderIdResDTO queryProviderByOrdersId(@PathVariable("ordersId") Long ordersId);

    /**
     * 差评/抽检驳回转复核不过时，延长服务者新手期单数（S4-B4）。
     *
     * @param serveProviderId 服务者id
     * @param cityCode        城市码，可为空
     */
    @PostMapping("/extendNewbieStage")
    void extendNewbieStage(@RequestParam("serveProviderId") Long serveProviderId,
                           @RequestParam(value = "cityCode", required = false) String cityCode);

}

