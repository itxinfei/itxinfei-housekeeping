package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 认证信息审核请求体

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 10:30

 **/

@Data

@Schema(description = "认证信息审核请求体")

public class CertificationAuditReqDTO {

    @Schema(description = "认证状态，2：认证成功，3认证失败", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer certificationStatus;



    @Schema(description = "驳回原因")

    private String rejectReason;

}

