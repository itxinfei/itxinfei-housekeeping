package com.itxinfei.housekeeping.orders.base.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 售后工单（需求文档 26 §2.2，orders 三库广播表）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("after_sale_ticket")
public class AfterSaleTicket implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 工单号 AS+yyyyMMdd+6位序列
     */
    private String ticketNo;

    /**
     * 订单id
     */
    private Long ordersId;

    /**
     * 服务单id
     */
    private Long ordersServeId;

    /**
     * 订单业务编码
     */
    private String ordersCode;

    /**
     * 下单用户id
     */
    private Long userId;

    /**
     * 服务者/机构id
     */
    private Long serveProviderId;

    /**
     * 类型，2：师傅、3：机构
     */
    private Integer serveProviderType;

    /**
     * 城市编码，运营分派用
     */
    private String cityCode;

    /**
     * 来源，见 AfterSaleSourceEnum
     */
    private Integer source;

    /**
     * 类型，见 AfterSaleTypeEnum
     */
    private Integer type;

    /**
     * 状态，见 AfterSaleStatusEnum
     */
    private Integer status;

    /**
     * 优先级，0普通 1紧急 2重大
     */
    private Integer priority;

    /**
     * 工单标题
     */
    private String title;

    /**
     * 发起方描述
     */
    private String content;

    /**
     * 凭证图，JSON 数组（对象存储 URL）
     */
    private String imageUrls;

    /**
     * 期望处理，1重做 2退款 3补偿 4仅反馈
     */
    private Integer expectType;

    /**
     * 受理人id
     */
    private Long handlerId;

    /**
     * 受理人姓名
     */
    private String handlerName;

    /**
     * 受理人最新回复
     */
    private String handlerNote;

    /**
     * 首次响应时间，SLA 计算基准
     */
    private LocalDateTime firstResponseAt;

    /**
     * 结案结论，见 AfterSaleCloseResultEnum
     */
    private Integer closeResult;

    /**
     * 补偿金额
     */
    private BigDecimal compensateAmount;

    /**
     * 关联退款单号
     */
    private String refundNo;

    /**
     * 走保险结案时的保单号/平台保障单号
     */
    private String insurancePolicyNo;

    /**
     * 关联工单（重做后二次投诉）
     */
    private Long relatedTicketId;

    /**
     * 未结案标记：未结案=1，结案后写本行id，配合唯一键 (orders_id,type,open_flag) 防重复建单
     */
    private Long openFlag;

    /**
     * 结案时间
     */
    private LocalDateTime closedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
