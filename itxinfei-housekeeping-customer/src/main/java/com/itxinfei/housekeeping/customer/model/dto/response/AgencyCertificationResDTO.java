package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 机构认证信息响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 11:51

 **/

@Data

@Schema(description = "机构认证信息响应值")

public class AgencyCertificationResDTO {

    /**

     * 主键

     */

    @Schema(description = "机构id")

    private Long id;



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

