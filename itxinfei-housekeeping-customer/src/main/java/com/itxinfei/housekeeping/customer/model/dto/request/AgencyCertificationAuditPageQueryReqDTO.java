package com.itxinfei.housekeeping.customer.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 机构分页查询请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 13:52

 **/

@Data

@Schema(description = "机构分页查询请求")

public class AgencyCertificationAuditPageQueryReqDTO extends PageQueryDTO {

    /**

     * 企业名称

     */

    @Schema(description = "企业名称")

    private String name;



    /**

     * 法人姓名

     */

    @Schema(description = "法人姓名")

    private String legalPersonName;



    /**

     * 审核状态，0：未审核，1：已审核

     */

    @Schema(description = "审核状态，0：未审核，1：已审核")

    private Integer auditStatus;



    /**

     * 认证状态，2：认证通过，3：认证失败

     */

    @Schema(description = "认证状态，2：认证通过，3：认证失败")

    private Integer certificationStatus;

}

