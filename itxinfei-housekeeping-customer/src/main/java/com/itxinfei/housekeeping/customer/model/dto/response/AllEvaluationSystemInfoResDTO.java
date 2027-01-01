package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 全部评价配置信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/23 10:46

 **/

@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "全部评价配置信息")

public class AllEvaluationSystemInfoResDTO {

    @Schema(description = "服务项评价配置信息")

    private EvaluationSystemInfoResDTO serveItemEvaluationSystemInfo;



    @Schema(description = "师傅评价配置信息")

    private EvaluationSystemInfoResDTO serveProviderEvaluationSystemInfo;

}

