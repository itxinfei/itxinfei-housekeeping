package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 异常订单池分页查询入参
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "异常订单池分页查询入参")
public class ExceptionOrderPageReqDTO extends PageQueryDTO {

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "服务项名称（模糊）")
    private String serveItemName;
}
