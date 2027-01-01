package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.io.Serializable;



/**

 * <p>

 * 银行账户新增或更新请求体

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-09-06

 */

@Data

@Schema(description = "银行账户新增或更新请求体")

public class BankAccountUpsertReqDTO implements Serializable {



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

     * 户名

     */

    @Schema(description = "户名", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 银行名称

     */

    @Schema(description = "银行名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String bankName;



    /**

     * 省

     */

    @Schema(description = "省", requiredMode = Schema.RequiredMode.REQUIRED)

    private String province;



    /**

     * 市

     */

    @Schema(description = "市", requiredMode = Schema.RequiredMode.REQUIRED)

    private String city;



    /**

     * 区

     */

    @Schema(description = "区", requiredMode = Schema.RequiredMode.REQUIRED)

    private String district;



    /**

     * 网点

     */

    @Schema(description = "网点", requiredMode = Schema.RequiredMode.REQUIRED)

    private String branch;



    /**

     * 银行账号

     */

    @Schema(description = "银行账号", requiredMode = Schema.RequiredMode.REQUIRED)

    private String account;



    /**

     * 开户证明

     */

    @Schema(description = "开户证明", requiredMode = Schema.RequiredMode.REQUIRED)

    private String accountCertification;

}

