package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * <p>

 * 地址薄新增更新

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-06

 */

@Data

@Schema(description = "地址薄新增更新")

public class AddressBookUpsertReqDTO {



    /**

     * 名称

     */

    @NotNull(message = "名称不能为空")

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String name;



    /**

     * 电话

     */

    @NotNull(message = "电话不能为空")

    @Schema(description = "电话", requiredMode = Schema.RequiredMode.REQUIRED)

    private String phone;



    /**

     * 省份

     */

    @NotNull(message = "省份不能为空")

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED)

    private String province;



    /**

     * 市级

     */

    @NotNull(message = "市级不能为空")

    @Schema(description = "市级", requiredMode = Schema.RequiredMode.REQUIRED)

    private String city;



    /**

     * 城市编码（已开通服务区域校验用，CU-ADR-002；旧客户端可不传）

     */

    @Schema(description = "城市编码")

    private String cityCode;



    /**

     * 区/县

     */

    @NotNull(message = "区/县不能为空")

    @Schema(description = "区/县", requiredMode = Schema.RequiredMode.REQUIRED)

    private String county;



    /**

     * 详细地址

     */

    @NotNull(message = "详细地址不能为空")

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED)

    private String address;



    /**

     * 是否为默认地址，0：否，1：是

     */

    @NotNull(message = "是否为默认地址不能为空")

    @Schema(description = "是否为默认地址，0：否，1：是", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer isDefault;



    /**

     * 经纬度

     */

    @Schema(description = "经纬度")

    private String location;

}

