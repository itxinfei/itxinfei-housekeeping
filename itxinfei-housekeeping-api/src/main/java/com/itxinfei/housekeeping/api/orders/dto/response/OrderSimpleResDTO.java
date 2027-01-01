package com.itxinfei.housekeeping.api.orders.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;



/**

 * 订单响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/20 21:19

 **/

@Data

@Schema(description = "订单简略响应数据")

public class OrderSimpleResDTO {

    /**

     * 订单id

     */

    @Schema(description = "订单id")

    private Long id;



    /**

     * 订单编码

     */

    @Schema(description = "订单编码")

    private String ordersCode;



    /**

     * 服务项id

     */

    @Schema(description = "服务项id")

    private Long serveItemId;



    /**

     * 服务项名称

     */

    @Schema(description = "服务项名称")

    private String serveItemName;



    /**

     * 服务项图片

     */

    @Schema(description = "服务项图片")

    private String serveItemImg;



    /**

     * 服务id

     */

    @Schema(description = "服务id")

    private Long serveId;



    /**

     * 订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消，700：已关闭

     */

    @Schema(description = "订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消，700：已关闭")

    private Integer ordersStatus;



    @Schema(description = "支付状态，0：待支付，1：支付成功")

    private Integer payStatus;



    @Schema(description = "退款状态，0：发起退款，1：退款中，2：退款成功  3：退款失败")

    private Integer refundStatus;

    /**

     * 评价状态，0：待评价，1：已评价

     */

    @Schema(description = "评价状态，0：待评价，1：已评价")

    private Integer evaluationStatus;

    /**

     * 单价

     */

    @Schema(description = "单价")

    private BigDecimal price;



    /**

     * 购买数量

     */

    @Schema(description = "购买数量")

    private Integer purNum;



    /**

     * 订单总金额

     */

    @Schema(description = "订单总金额")

    private BigDecimal totalAmount;



    /**

     * 实际支付金额

     */

    @Schema(description = "实际支付金额")

    private BigDecimal realPayAmount;



    /**

     * 服务详细地址

     */

    @Schema(description = "服务详细地址")

    private String serveAddress;



    /**

     * 联系人手机号

     */

    @Schema(description = "联系人手机号")

    private String contactsPhone;



    /**

     * 联系人姓名

     */

    @Schema(description = "联系人姓名")

    private String contactsName;



    /**

     * 服务开始时间

     */

    @Schema(description = "服务开始时间")

    private LocalDateTime serveStartTime;



    /**

     * 服务结束时间

     */

    @Schema(description = "服务结束时间")

    private LocalDateTime serveEndTime;



    /**

     * 排序字段（serve_start_time秒级时间戳+订单id后6位）

     */

    @Schema(description = "排序字段（serve_start_time秒级时间戳+订单id后6位）")

    private Long sortBy;



    /**

     * 创建时间

     */

    @Schema(description = "创建时间")

    private LocalDateTime createTime;



    /**

     * 更新时间

     */

    @Schema(description = "更新时间")

    private LocalDateTime updateTime;

}

