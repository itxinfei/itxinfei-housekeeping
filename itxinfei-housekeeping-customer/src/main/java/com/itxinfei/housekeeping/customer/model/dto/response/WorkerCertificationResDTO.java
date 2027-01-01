package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 服务人员申认证信息响应值

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/6 11:51

 **/

@Data

@Schema(description = "服务人员认证信息响应值")

public class WorkerCertificationResDTO {

    /**

     * 主键

     */

    @Schema(description = "服务人员id")

    private Long id;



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

     * 身份证正面

     */

    @Schema(description = "身份证正面")

    private String frontImg;



    /**

     * 身份证反面

     */

    @Schema(description = "身份证反面")

    private String backImg;



    /**

     * 证明资料

     */

    @Schema(description = "证明资料")

    private String certificationMaterial;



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

