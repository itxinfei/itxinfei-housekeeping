package com.itxinfei.housekeeping.foundations.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务项分页查询类

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 12:43

 **/

@Data

@Schema(description = "服务项分页查询类")

public class ServeItemPageQueryReqDTO extends PageQueryDTO {



    @Schema(description = "服务项名称")

    private String name;



    @Schema(description = "服务类型id")

    private Long serveTypeId;



    @Schema(description = "活动状态，0：草稿，1禁用，2启用")

    private Integer activeStatus;

}

