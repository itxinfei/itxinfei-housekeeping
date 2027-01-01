package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务人员申请资质认证

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 10:24

 **/

@Data

@Schema(description = "服务人员认证申请请求体")

public class WorkerCertificationAuditAddReqDTO {

    @Schema(description = "服务人员id")

    private Long serveProviderId;



    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    @Schema(description = "身份证号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String idCardNo;



    @Schema(description = "身份证正面", requiredMode = Schema.RequiredMode.REQUIRED)

    private String frontImg;



    @Schema(description = "身份证反面", requiredMode = Schema.RequiredMode.REQUIRED)

    private String backImg;



    @Schema(description = "证明资料", requiredMode = Schema.RequiredMode.REQUIRED)

    private String certificationMaterial;

}

