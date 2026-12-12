package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.util.List;



@Data

@Schema(description = "服务单列表，无分页")

@NoArgsConstructor

@AllArgsConstructor

public class OrdersServeListResDTO {



    @Schema(description = "服务单列表")

    private List<OrdersServeResDTO> ordersServes;

}

