package com.itxinfei.housekeeping.api.trade.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单保障（保险）信息（需求文档 26 §3）
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Accessors(chain = true)
@Schema(description = "订单保障信息")
public class InsuranceResDTO {

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "保障/保司编码：internal 平台保障，none 未配置，其它为保司编码")
    private String insurerCode;

    @Schema(description = "产品编码")
    private String productCode;

    @Schema(description = "保单号，internal 模式下为平台保障单号")
    private String policyNo;

    @Schema(description = "保费")
    private BigDecimal premium;

    @Schema(description = "保障范围快照 JSON")
    private String coverageJson;

    @Schema(description = "状态：0待出单 1已生效 2已退保 3出单失败 4已理赔")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "是否真实保单；false 表示平台保障（自保兜底），对外文案不可写保险")
    private Boolean realPolicy;

    @Schema(description = "生效时间")
    private LocalDateTime effectiveAt;

    @Schema(description = "失效时间")
    private LocalDateTime expireAt;

    @Schema(description = "失败原因")
    private String failReason;
}
