package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务范围设置模型")

public class ServeScopeSetReqDTO {

    /**

     * 城市编码

     */

    @Schema(description = "城市编码", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message="请求失败")

    private String cityCode;



    @Schema(description = "城市名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message="请求失败")

    private String cityName;

    /**

     * 坐标经纬度，例如经度,纬度

     */

    @Schema(description = "坐标经纬度，例如经度,纬度", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message="请求失败")

    private String location;

    /**

     * 意向接单范围

     */

    @Schema(description = "意向接单范围", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message="请求失败")

    private String intentionScope;

}

