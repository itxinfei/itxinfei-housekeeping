package com.itxinfei.housekeeping.trade.model.domain;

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
 * 订单保障（保险随单，需求文档 26 §3）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("order_insurance")
public class OrderInsurance implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 订单id
     */
    private Long ordersId;

    /**
     * 交易单号
     */
    private String tradingOrderNo;

    /**
     * 保司/经纪渠道编码，internal 表示平台自保兜底
     */
    private String insurerCode;

    /**
     * 产品/方案编码
     */
    private String productCode;

    /**
     * 保单号，出单成功后回填
     */
    private String policyNo;

    /**
     * 保费
     */
    private BigDecimal premium;

    /**
     * 保障范围快照，支付时冻结
     */
    private String coverageJson;

    /**
     * 状态，见 InsuranceStatusEnum
     */
    private Integer status;

    private LocalDateTime effectiveAt;

    private LocalDateTime expireAt;

    private Integer retryCount;

    private String failReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
