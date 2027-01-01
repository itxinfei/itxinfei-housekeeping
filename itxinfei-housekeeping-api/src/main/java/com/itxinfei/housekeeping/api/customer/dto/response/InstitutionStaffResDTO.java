package com.itxinfei.housekeeping.api.customer.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;

import java.util.List;



/**

 * 机构下属服务人员响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/18 20:45

 **/

@Data

@Schema(description = "机构下属服务人员响应数据")

public class InstitutionStaffResDTO {

    /**

     * 服务人员id

     */

    @Schema(description = "服务人员id")

    private Long id;



    /**

     * 编号

     */

    @Schema(description = "编号")

    private String code;



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;



    /**

     * 电话

     */

    @Schema(description = "电话")

    private String phone;



    /**

     * 综合评分

     */

    @Schema(description = "综合评分")

    private Double score;



    /**

     * 身份证号

     */

    @Schema(description = "身份证号")

    private String idCardNo;



    /**

     * 证明资料列表

     */

    @Schema(description = "证明资料列表")

    private List<String> certificationImgs;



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

