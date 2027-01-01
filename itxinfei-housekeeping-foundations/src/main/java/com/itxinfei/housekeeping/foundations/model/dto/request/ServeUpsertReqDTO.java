package com.itxinfei.housekeeping.foundations.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;



/**

 * 服务新增更新

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/7/3 14:43

 **/

@Data

@Schema(description = "服务新增更新")

public class ServeUpsertReqDTO {



    /**

     * 服务id

     */

    @Schema(description = "服务id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long serveItemId;



    /**

     * 区域id

     */

    @Schema(description = "区域id", requiredMode = Schema.RequiredMode.REQUIRED)

    private Long regionId;



    /**

     * 价格

     */

    @Schema(description = "价格", requiredMode = Schema.RequiredMode.REQUIRED)

    private BigDecimal price;

}

