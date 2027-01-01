package com.itxinfei.housekeeping.api.customer.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;



/**

 * <p>

 * 地址薄

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-06

 */

@Data

@Schema(description = "地址薄详情")

public class AddressBookResDTO {



    /**

     * 主键

     */

    @Schema(description = "地址薄id")

    private Long id;



    /**

     * 用户id

     */

    @Schema(description = "用户id")

    private Long userId;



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

     * 省份

     */

    @Schema(description = "省份")

    private String province;



    /**

     * 市级

     */

    @Schema(description = "市级")

    private String city;



    /**

     * 城市编码（CU-ADR-002）

     */

    @Schema(description = "城市编码")

    private String cityCode;



    /**

     * 区/县

     */

    @Schema(description = "区/县")

    private String county;



    /**

     * 详细地址

     */

    @Schema(description = "详细地址")

    private String address;



    /**

     * 经度

     */

    @Schema(description = "经度")

    private Double lon;



    /**

     * 纬度

     */

    @Schema(description = "纬度")

    private Double lat;



    /**

     * 是否为默认地址，0：否，1：是

     */

    @Schema(description = "是否为默认地址，0：否，1：是")

    private Integer isDefault;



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

