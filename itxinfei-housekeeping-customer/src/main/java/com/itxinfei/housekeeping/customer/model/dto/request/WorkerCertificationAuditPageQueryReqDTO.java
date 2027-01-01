package com.itxinfei.housekeeping.customer.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务人员分页查询请求

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 13:52

 **/

@Data

@Schema(description = "服务人员分页查询请求")

public class WorkerCertificationAuditPageQueryReqDTO extends PageQueryDTO {

    /**

     * 姓名

     */

    @Schema(description = "姓名")

    private String name;



    /**

     * 身份证号

     */

    @Schema(description = "身份证号")

    private String idCardNo;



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

