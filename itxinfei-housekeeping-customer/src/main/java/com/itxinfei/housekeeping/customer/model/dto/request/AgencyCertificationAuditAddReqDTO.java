package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 机构认证申请

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 09:30

 **/

@Data

@Schema(description = "机构认证申请")

public class AgencyCertificationAuditAddReqDTO {

    @Schema(description = "机构id")

    private Long serveProviderId;



    @Schema(description = "企业名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    @Schema(description = "统一社会信用代码", requiredMode = Schema.RequiredMode.REQUIRED)

    private String idNumber;



    @Schema(description = "法人姓名", requiredMode = Schema.RequiredMode.REQUIRED)

    private String legalPersonName;



    @Schema(description = "法人身份证号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String legalPersonIdCardNo;



    @Schema(description = "营业执照", requiredMode = Schema.RequiredMode.REQUIRED)

    private String businessLicense;

}

