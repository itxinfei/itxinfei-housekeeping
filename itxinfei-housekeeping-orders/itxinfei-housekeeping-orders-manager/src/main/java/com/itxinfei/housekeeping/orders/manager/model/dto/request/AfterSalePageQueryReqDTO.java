package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 售后工单分页查询
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Data
@Schema(description = "工单分页查询")
public class AfterSalePageQueryReqDTO {

    @Schema(description = "页码，默认1")
    private Long pageNo;

    @Schema(description = "每页条数，默认10，上限50")
    private Long pageSize;

    @Schema(description = "状态，0待受理 1处理中 2待客户补充 3已解决 4已关闭")
    private Integer status;

    @Schema(description = "类型，1损坏 2加项 3质量 4超时 5爽约 6其他")
    private Integer type;

    @Schema(description = "城市编码，运营端按城市筛选")
    private String cityCode;

    @Schema(description = "是否只看超首响，运营端使用")
    private Boolean overdueOnly;

    public long validPageNo() {
        return pageNo == null || pageNo < 1 ? 1L : pageNo;
    }

    public long validPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10L;
        }
        return Math.min(pageSize, 50L);
    }
}
