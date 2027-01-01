package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 机构申请认证信息响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 11:51

 **/

@Data

@Schema(description = "机构申请认证信息响应值")

public class AgencyCertificationAuditResDTO {

    /**

     * 主键

     */

    @Schema(description = "主键")

    private Long id;



    /**

     * 服务人员id

     */

    @Schema(description = "服务人员id")

    private Long serveProviderId;



    /**

     * 企业名称

     */

    @Schema(description = "企业名称")

    private String name;



    /**

     * 统一社会信用代码

     */

    @Schema(description = "统一社会信用代码")

    private String idNumber;



    /**

     * 法人姓名

     */

    @Schema(description = "法人姓名")

    private String legalPersonName;



    /**

     * 法人身份证号

     */

    @Schema(description = "法人身份证号")

    private String legalPersonIdCardNo;



    /**

     * 营业执照

     */

    @Schema(description = "营业执照")

    private String businessLicense;



    /**

     * 审核状态，0：未审核，1：已审核

     */

    @Schema(description = "审核状态，0：未审核，1：已审核")

    private Integer auditStatus;



    /**

     * 审核人id

     */

    @Schema(description = "审核人id")

    private Long auditorId;



    /**

     * 审核人姓名

     */

    @Schema(description = "审核人姓名")

    private String auditorName;



    /**

     * 审核时间

     */

    @Schema(description = "审核时间")

    private LocalDateTime auditTime;



    /**

     * 认证状态，1：认证中，2：认证成功，3认证失败

     */

    @Schema(description = "认证状态，1：认证中，2：认证成功，3认证失败")

    private Integer certificationStatus;



    /**

     * 驳回原因

     */

    @Schema(description = "驳回原因")

    private String rejectReason;



    /**

     * 创建时间

     */

    @Schema(description = "创建时间")

    private LocalDateTime createTime;



    /**

     * 更新时间

     */

    @Schema(description = "更新时间")

    private LocalDateTime updateTime;

}

