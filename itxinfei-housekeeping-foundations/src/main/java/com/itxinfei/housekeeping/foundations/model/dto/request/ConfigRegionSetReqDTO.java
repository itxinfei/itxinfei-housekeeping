package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



@Schema(description = "区域配置")

@Data

public class ConfigRegionSetReqDTO {



    /**

     * 区域id

     */

    @Schema(description = "区域id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long id;

    /**

     * 城市编码

     */

    @Schema(description = "区域编码", requiredMode = Schema.RequiredMode.REQUIRED)

    private String cityCode;



    /**

     * （个体）接单量限制

     */

    @Schema(description = "区域个人接单数量限制（单位个）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer staffReceiveOrderMax;



    /**

     * （企业）接单量限制值

     */

    @Schema(description = "区域企业接单数量限制，（单位个）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer institutionReceiveOrderMax;



    /**

     * （个体）服务范围半径

     */

    @Schema(description = "个人服务半径，（单位km）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer staffServeRadius;



    /**

     * （企业）服务范围半径

     */

    @Schema(description = "企业服务半径（单位km）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer institutionServeRadius;



    /**

     * 分流间隔（单位分钟），即下单时间与服务预计开始时间的间隔

     */

    @Schema(description = "分流间隔（单位分钟），即下单时间与服务预计开始时间的间隔", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer diversionInterval;



    /**

     * 抢单超时时间间隔（单位分钟），从支付成功进入抢单后超过当前时间抢单派单同步进行

     */

    @Schema(description = "抢单超时时间间隔（单位分钟）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer seizeTimeoutInterval;



    /**

     * 派单策略，1：距离优先策略，2：评分优先策略，3：接单量优先策略

     */

    @Schema(description = "派单策略，1：距离优先策略，2：评分优先策略，3：接单量优先策略", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer dispatchStrategy;



    /**

     * 派单每轮时间间隔,（单位s）

     */

    @Schema(description = "派单每轮时间间隔,（单位s）", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer dispatchPerRoundInterval;

}

