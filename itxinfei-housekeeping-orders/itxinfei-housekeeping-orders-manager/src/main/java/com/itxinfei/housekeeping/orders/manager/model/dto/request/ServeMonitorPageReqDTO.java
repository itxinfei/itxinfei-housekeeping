package com.itxinfei.housekeeping.orders.manager.model.dto.request;

import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 运营端服务单监管分页查询入参（OP-ORD-006）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Schema(description = "运营端服务单监管分页查询入参")
public class ServeMonitorPageReqDTO extends PageQueryDTO {

    @Schema(description = "城市编码，可选")
    private String cityCode;

    @Schema(description = "服务者类型：2 个体 / 3 机构，可选")
    private Integer serveProviderType;

    @Schema(description = "服务人员/机构id，可选")
    private Long serveProviderId;

    @Schema(description = "预约时间起（含），yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime minServeTime;

    @Schema(description = "预约时间止（不含），yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime maxServeTime;
}
