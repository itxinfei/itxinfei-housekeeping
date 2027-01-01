package com.itxinfei.housekeeping.api.customer.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * 用户信息响应

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-04

 */

@Data

@Schema(description = "用户信息响应")

public class CommonUserResDTO {



    /**

     * 用户id

     */

    @Schema(description = "用户id")

    private Long id;



    /**

     * 昵称

     */

    @Schema(description = "昵称")

    private String nickname;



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

     * 微信 openId（JSAPI 支付下单透传，内部接口返回）

     */

    @Schema(description = "微信 openId")

    private String openId;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结")

    private Integer status;



    /**

     * 账号冻结原因

     */

    @Schema(description = "账号冻结原因")

    private String accountLockReason;



    /**

     * 下单次数

     */

    @Schema(description = "下单次数")

    private Integer orderNumber;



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

