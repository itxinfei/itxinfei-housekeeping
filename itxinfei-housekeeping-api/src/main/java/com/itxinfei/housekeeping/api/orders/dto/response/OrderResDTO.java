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

@Schema(description = "订单响应数据")

public class OrderResDTO {

    /**

     * 订单id

     */

    @Schema(description = "订单id")

    private Long id;



    /**

     * 订单编码

     */

    @Deprecated

    @Schema(description = "订单编码")

    private String ordersCode;



    /**

     * 服务类型id

     */

    @Schema(description = "服务类型id")

    private Long serveTypeId;


    /**

     * 城市编码

     */

    @Schema(description = "城市编码")

    private String cityCode;



    /**

     * 服务类型名称

     */

    @Schema(description = "服务类型名称")

    private String serveTypeName;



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

     * 服务单位

     */

    @Schema(description = "服务单位")

    private Integer unit;



    /**

     * 服务id

     */

    @Schema(description = "服务id")

    private Long serveId;



    /**

     * 订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消

     */

    @Schema(description = "订单状态，0：待支付，100：派单中，200：待服务，300：服务中，500：订单完成，600：订单取消")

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

     * 原价小计（单价 × 数量，佣金基数）

     */

    @Schema(description = "原价小计（单价 × 数量）")

    private BigDecimal totalAmount;



    /**

     * 实际支付金额

     */

    @Schema(description = "实际支付金额")

    private BigDecimal realPayAmount;



    /**

     * 优惠金额（折扣 + 免上门费合计）

     */

    @Schema(description = "优惠金额（折扣 + 免上门费合计）")

    private BigDecimal discountAmount;



    /**

     * 次卡id（非次卡单为空）

     */

    @Schema(description = "次卡id（非次卡单为空）")

    private Long passId;



    /**

     * 本单上门费快照

     */

    @Schema(description = "本单上门费快照")

    private BigDecimal visitFee;



    /**

     * 次卡折扣中平台承担部分（结算 item_type=5 读）

     */

    @Schema(description = "次卡折扣中平台承担部分（结算 item_type=5 读）")

    private BigDecimal passDiscountAmount;



    /**

     * 免掉的上门费（平台承担，结算 item_type=5 读）

     */

    @Schema(description = "免掉的上门费（平台承担，结算 item_type=5 读）")

    private BigDecimal freeVisitFeeAmount;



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

     * 服务人id，机构接单则该id为机构下属服务人员

     */

    @Schema(description = "服务人id，机构接单则该id为机构下属服务人员")

    private Long serverId;



    /**

     * 服务人姓名

     */

    @Schema(description = "服务人姓名")

    private String serverName;



    /**

     * 支付超时时间，该时间只对待支付有意义

     */

    @Schema(description = "支付超时时间，该时间只对待支付有意义")

    private LocalDateTime paymentTimeout;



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

     * 服务实际开始时间

     */

    @Schema(description = "服务实际开始时间")

    private LocalDateTime serveActualStartTime;



    /**

     * 服务实际结束时间

     */

    @Schema(description = "服务实际结束时间")

    private LocalDateTime serveActualEndTime;



    /**

     * 取消/关闭原因

     */

    @Schema(description = "取消/关闭原因")

    private String cancelReason;



    /**

     * 取消时间

     */

    @Schema(description = "取消/退款时间")

    private LocalDateTime cancelTime;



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

