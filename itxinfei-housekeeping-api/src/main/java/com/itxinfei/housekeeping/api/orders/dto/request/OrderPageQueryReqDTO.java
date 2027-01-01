package com.itxinfei.housekeeping.api.orders.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;

import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDateTime;

import java.util.List;



/**

 * 订单分页查询请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/20 21:17

 **/

@Data

@Schema(description = "订单分页查询请求")

public class OrderPageQueryReqDTO extends PageQueryDTO {

    /**

     * 订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消

     */

    @Schema(description = "订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消")

    private Integer ordersStatus;



    /**

     * 用户id

     */

    @Schema(description = "用户id")

    private Long userId;



    /**

     * 订单id

     */

    @Schema(description = "订单id")

    private Long ordersId;



    /**

     * 客户电话

     */

    @Schema(description = "客户电话")

    private String contactsPhone;



    /**

     * 最小创建时间

     */

    @Schema(description = "最小创建时间")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime minCreateTime;



    /**

     * 最大创建时间

     */

    @Schema(description = "最大创建时间")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime maxCreateTime;



    /**

     * 订单id列表

     */

    @Schema(description = "订单id列表")

    private List<Long> ordersIdList;

}

