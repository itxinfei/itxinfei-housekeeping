package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 根据对象属性分页查询评价请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 21:19

 **/

@Data

@Schema(description = "根据对象属性分页查询评价请求")

public class EvaluationPageByTargetReqDTO {



    @Schema(description = "评价类型id，6：服务评价，7：师傅评价", requiredMode = Schema.RequiredMode.REQUIRED)

    private String targetTypeId;



    @Schema(description = "评价对象id，服务评价 - 服务项id，师傅评价 - 服务人员/机构id")

    private String targetId;



    @Schema(description = "页码，默认为1")

    private Integer pageNo;



    @Schema(description = "页面大小，默认为10")

    private Integer pageSize;



    @Schema(description = "排序字段，1为按评价时间排序，2为按热度排序", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer sortBy;

}

