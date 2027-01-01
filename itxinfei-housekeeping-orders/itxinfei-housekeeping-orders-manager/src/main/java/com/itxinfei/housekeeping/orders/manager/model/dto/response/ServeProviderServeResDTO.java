package com.itxinfei.housekeeping.orders.manager.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.math.BigDecimal;

import java.time.LocalDateTime;

import java.util.List;



/**

 * 服务人员/机构服务数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/15 14:26

 **/

@Data

@Schema(description = "服务人员/机构服务数据")

public class ServeProviderServeResDTO {



    @Schema(description = "订单id")

    private Long id;



    @Schema(description = "服务名称")

    private String serveItemName;



    @Schema(description = "机构下属服务人员id")

    private Long institutionStaffId;



    @Schema(description = "机构下属服务人员姓名")

    private String institutionStaffName;



    @Schema(description = "机构下属服务人员电话")

    private String institutionStaffPhone;



    /**

     * 服务前照片

     */

    @Schema(description = "服务前照片")

    private List<String> serveBeforeImgs;



    /**

     * 服务后照片

     */

    @Schema(description = "服务后照片")

    private List<String> serveAfterImgs;



    /**

     * 实际支付金额

     */

    @Schema(description = "实际支付金额")

    private BigDecimal ordersAmount;



    /**

     * 评分

     */

    @Schema(description = "评分")

    private Double score;



    /**

     * 实际服务完结时间

     */

    @Schema(description = "实际服务完结时间")

    private LocalDateTime realServeEndTime;

}

