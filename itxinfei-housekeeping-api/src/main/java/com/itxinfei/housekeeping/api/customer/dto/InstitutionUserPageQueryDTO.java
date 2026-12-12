package com.itxinfei.housekeeping.api.customer.dto;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



@Data

@Schema(description = "机构用户查询条件模型")

public class InstitutionUserPageQueryDTO extends PageQueryDTO {

    private String name;

    private String phone;

    private Integer status;

}

