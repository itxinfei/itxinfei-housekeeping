package com.itxinfei.housekeeping.orders.history.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;

import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDateTime;



@Schema(description = "历史服务单分页查询模型")

@Data

public class HistoryOrdersServeListQueryReqDTO{



    @Schema(description = "时间查询下限")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime minSortTime;

    @Schema(description = "时间查询上限")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime maxSortTime;

    @Schema(description = "上次查询排序时间")

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime lastSortTime;

}

