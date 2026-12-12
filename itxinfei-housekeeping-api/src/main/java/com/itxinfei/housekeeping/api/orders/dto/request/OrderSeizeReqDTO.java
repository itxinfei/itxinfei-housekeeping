package com.itxinfei.housekeeping.api.orders.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "抢单模型")

public class OrderSeizeReqDTO {

    @Schema(description = "抢单id")

    private Long seizeId;

    @Schema(description = "服务人员或机构id")

    private Long serveProviderId;

    @Schema(description = "服务人员或机构类型，2：服务人员，3：机构")

    private Integer serveProviderType;

}

