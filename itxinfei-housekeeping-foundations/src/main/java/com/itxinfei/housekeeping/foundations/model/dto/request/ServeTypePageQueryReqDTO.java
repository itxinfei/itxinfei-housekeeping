package com.itxinfei.housekeeping.foundations.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;



/**

 * 服务类型分页查询类

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/4 12:43

 **/

@Data

@Schema(description = "服务类型分页查询类")

public class ServeTypePageQueryReqDTO extends PageQueryDTO {

}

