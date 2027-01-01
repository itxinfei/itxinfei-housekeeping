package com.itxinfei.housekeeping.market.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 运营端手动作废优惠券入参（OP-CPN-003）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端手动作废优惠券入参")
public class CouponVoidReqDTO {

    /**
     * 待作废券id列表，单次最多 100 张
     */
    @NotEmpty(message = "请选择要作废的优惠券")
    @Size(max = 100, message = "单次最多作废 100 张券")
    @Schema(description = "待作废券id列表，单次最多 100 张")
    private List<Long> ids;

    /**
     * 作废原因（必填）
     */
    @NotBlank(message = "作废原因不能为空")
    @Schema(description = "作废原因")
    private String reason;
}
