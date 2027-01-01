package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.io.Serializable;

import java.time.LocalDateTime;



/**

 * <p>

 * 银行账户响应体

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-09-06

 */

@Data

@Schema(description = "银行账户响应体")

public class BankAccountResDTO implements Serializable {



    /**

     * 服务人员/机构id

     */

    @Schema(description = "服务人员/机构id")

    private Long id;



    /**

     * 类型，2：服务人员，3：服务机构

     */

    @Schema(description = "类型，2：服务人员，3：服务机构")

    private Integer type;



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;



    /**

     * 银行名称

     */

    @Schema(description = "银行名称")

    private String bankName;



    /**

     * 省

     */

    @Schema(description = "省")

    private String province;



    /**

     * 市

     */

    @Schema(description = "市")

    private String city;



    /**

     * 区

     */

    @Schema(description = "区")

    private String district;



    /**

     * 网点

     */

    @Schema(description = "网点")

    private String branch;



    /**

     * 银行账号

     */

    @Schema(description = "银行账号")

    private String account;



    /**

     * 开户证明

     */

    @Schema(description = "开户证明")

    private String accountCertification;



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

