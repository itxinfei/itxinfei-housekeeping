package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.Date;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务单分页查询相关模型")

public class OrdersServePageQueryReqDTO extends PageQueryDTO {



    @Schema(description = "服务状态，0：待分配，1：待上门，2：服务中（待完工），3：服务完成,4:取消，5：被退单")

    private Integer serveStatus;



    @Schema(description = "服务单编码")

    private Long id;



    @Schema(description = "服务项id")

    private String serveItemId;



    @Schema(description = "服务时间 - 最小")

    private Date minServeStartTime;



    @Schema(description = "服务时间 - 最大")

    private Date maxServeStartTime;

}

