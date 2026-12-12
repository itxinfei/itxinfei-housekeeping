package com.itxinfei.housekeeping.api.customer.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Data

@Schema(description = "服务人员或机构简单信息模型")

public class ServeProviderSimpleResDTO {

    @Schema(description = "服务人员或机构id")

    private Long id;

    @Schema(description = "服务人员姓名")

    private String name;

    @Schema(description = "服务人员或机构手机号")

    private String phone;

}

