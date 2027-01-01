package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 服务人员/机构信息

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/18 10:01

 **/

@Data

@Schema(description = "服务人员/机构信息")

public class ServeProviderInfoResDTO {

    /**

     * 主键

     */

    @Schema(description = "服务人员/机构id")

    private Long id;



    /**

     * 编号

     */

    @Schema(description = "编号")

    private String code;



    /**

     * 姓名

     */

    @Schema(description = "姓名")

    private String name;



    /**

     * 电话

     */

    @Schema(description = "电话")

    private String phone;



    /**

     * 头像

     */

    @Schema(description = "头像")

    private String avatar;





    /**

     * 综合评分

     */

    @Schema(description = "综合评分")

    private Double score;



    /**

     * 好评率

     */

    @Schema(description = "好评率")

    private String goodLevelRate;

}

