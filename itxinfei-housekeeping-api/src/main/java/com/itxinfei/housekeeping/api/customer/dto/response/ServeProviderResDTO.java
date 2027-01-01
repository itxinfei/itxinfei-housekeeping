package com.itxinfei.housekeeping.api.customer.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * <p>

 * 服务人员/机构响应数据

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-17

 */

@Data

@Schema(description = "服务人员或机构响应数据")

public class ServeProviderResDTO {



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

     * 类型，2：服务人员，3：服务机构

     */

    @Schema(description = "类型，2：服务人员，3：服务机构")

    private Integer type;



    /**

     * 姓名

     */

    @Schema(description = "姓名")

    private String name;



    /**

     * 头像

     */

    @Schema(description = "头像")

    private String avatar;



    /**

     * 电话

     */

    @Schema(description = "电话")

    private String phone;



    /**

     * 状态，0：正常，1：冻结

     */

    @Schema(description = "状态，0：正常，1：冻结")

    private Integer status;



    /**

     * 认证状态，0：未认证，1：认证中，2：认证通过。3：认证失败

     */

    @Schema(description = "认证状态，0：未认证，1：认证中，2：认证通过。3：认证失败")

    private Integer verifyStatus;



    @Schema(description = "经度")

    private Double lon;



    @Schema(description = "纬度")

    private Double lat;



    @Schema(description = "所在城市编码")

    private String cityCode;



    @Schema(description = "设置状态,0:未完成首次设置，1：已完成首次设置")

    private Integer settingsStatus;



    @Schema(description = "当前是否可以接单")

    private Boolean canPickUp;

    /**
     * 准入能力位：false 不可抢单（材料过期/驳回/复审），true 可抢单（S4-B2，能力级，不改账号状态）
     */
    @Schema(description = "准入能力位：是否可抢单（材料过期/驳回时为 false）")
    private Boolean canSeize;

    /**
     * 停抢单原因（材料过期/驳回/复审等，能力级）
     */
    @Schema(description = "停抢单原因")
    private String blockReason;



    /**

     * 账号冻结原因

     */

    @Schema(description = "账号冻结原因")

    private String accountLockReason;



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

