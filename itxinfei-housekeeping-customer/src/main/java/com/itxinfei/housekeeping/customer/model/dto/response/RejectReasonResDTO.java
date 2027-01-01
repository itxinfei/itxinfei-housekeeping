package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 驳回原因

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/7 09:29

 **/

@Data

@Schema(description = "驳回原因响应数据")

@NoArgsConstructor

@AllArgsConstructor

public class RejectReasonResDTO {

    @Schema(description = "驳回原因")

    private String rejectReason;

}

