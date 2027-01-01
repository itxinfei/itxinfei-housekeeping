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
 * 服务承诺命中记录（需求文档 26 §4.2，orders 三库广播表）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("promise_record")
public class PromiseRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 订单id
     */
    private Long ordersId;

    /**
     * 服务单id
     */
    private Long ordersServeId;

    /**
     * 承诺编码，见 PromiseCodeEnum
     */
    private String promiseCode;

    /**
     * 命中依据，如"预约10:00实到10:22，迟到22分钟"
     */
    private String hitReason;

    /**
     * 命中时间
     */
    private LocalDateTime hitAt;

    /**
     * 预约开始时间
     */
    private LocalDateTime appointTime;

    /**
     * 实际打卡时间
     */
    private LocalDateTime actualTime;

    /**
     * 迟到分钟
     */
    private Integer lateMinutes;

    /**
     * 补偿方式，见 PromiseCompensateTypeEnum
     */
    private Integer compensateType;

    /**
     * 券面额或退款金额
     */
    private BigDecimal compensateValue;

    /**
     * 关联工单id
     */
    private Long ticketId;

    /**
     * 重做单id（0 元重做订单，REDO 专用；建单失败时为空，转人工）
     */
    private Long redoOrdersId;

    /**
     * 状态，见 PromiseStateEnum
     */
    private Integer state;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
