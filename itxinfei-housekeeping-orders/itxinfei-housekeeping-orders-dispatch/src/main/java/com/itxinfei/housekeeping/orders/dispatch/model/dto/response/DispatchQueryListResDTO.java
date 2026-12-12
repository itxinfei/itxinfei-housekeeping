package com.itxinfei.housekeeping.orders.dispatch.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.util.List;



@Data

@Schema(description = "派单列表响应参数")

@NoArgsConstructor

@AllArgsConstructor

public class DispatchQueryListResDTO {

    @Schema(description = "派单列表")

    private List<OrdersDispatchResDTO> list;

}

