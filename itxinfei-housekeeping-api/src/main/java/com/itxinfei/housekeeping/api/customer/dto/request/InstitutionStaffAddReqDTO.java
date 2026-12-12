package com.itxinfei.housekeeping.api.customer.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



@Data

@Schema(description = "机构服务人员添加接口")

public class InstitutionStaffAddReqDTO {



    @Schema(description = "机构服务人员id")

    private Long id;



    @Schema(description = "机构id")

    private Long institutionId;



    /**

     * 名称

     */

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 电话

     */

    @Schema(description = "电话", requiredMode = Schema.RequiredMode.REQUIRED)

    private String phone;



    /**

     * 身份证号

     */

    @Schema(description = "身份证号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String idCardNo;



    /**

     * 证明资料列表

     */

    @Schema(description = "证明资料列表")

    private List<String> certificationImgs;

}

