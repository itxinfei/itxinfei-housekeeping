package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 服务人员/机构

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/4 20:27

 **/

@Data

@Schema(description = "服务人员/机构")

public class ServeProviderListResDTO {

    /**

     * 服务人员/机构id

     */

    @Schema(description = "服务人员/机构id")

    private  Long id;



    /**

     * 名称

     */

    @Schema(description = "名称")

    private String name;



    /**

     * 手机号

     */

    @Schema(description = "手机号")

    private String phone;



    /**

     * 身份证号/统一社会信用代码

     */

    @Schema(description = "身份证号/统一社会信用代码")

    private String idNumber;



    /**

     * 城市名称

     */

    @Schema(description = "城市名称")

    private String cityName;



    /**

     * 是否可以接单，0：关闭接单，1：开启接单

     */

    @Schema(description = "是否可以接单，0：关闭接单，1：开启接单")

    private Integer canPickUp;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结")

    private Integer status;



    /**

     * 认证时间

     */

    @Schema(description = "认证时间")

    private LocalDateTime certificationTime;

}

