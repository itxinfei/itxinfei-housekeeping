package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



/**

 * 插入更新机构下属服务人员

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 20:20

 **/

@Data

@Schema(description = "插入更新机构下属服务人员")

public class InstitutionStaffUpsertReqDTO {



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

