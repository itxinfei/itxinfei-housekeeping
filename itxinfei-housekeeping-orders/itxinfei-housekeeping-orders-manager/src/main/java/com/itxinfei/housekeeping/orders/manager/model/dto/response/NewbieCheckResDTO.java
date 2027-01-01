package com.itxinfei.housekeeping.orders.manager.model.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新手单抽检清单条目（S4-B4）：前 N 单 100% 进人工抽检队列。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "新手单抽检清单条目")
public class NewbieCheckResDTO {

    @Schema(description = "服务单id")
    private Long id;

    @Schema(description = "订单id")
    private Long ordersId;

    @Schema(description = "服务者id")
    private Long serveProviderId;

    @Schema(description = "服务者类型：2 个体 / 3 机构")
    private Integer serveProviderType;

    @Schema(description = "服务分类id")
    private Long serveTypeId;

    @Schema(description = "服务项id")
    private Long serveItemId;

    @Schema(description = "服务项名称")
    private String serveItemName;

    @Schema(description = "服务单状态")
    private Integer serveStatus;

    @Schema(description = "新手期累计延长单数")
    private Integer newbieExtendCount;

    @Schema(description = "服务前照片")
    private List<String> serveBeforeImgs;

    @Schema(description = "服务后照片")
    private List<String> serveAfterImgs;

    @Schema(description = "实际服务完结时间")
    private LocalDateTime realServeEndTime;
}
